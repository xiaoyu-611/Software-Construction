package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 提交预约 Servlet（任务 20 方案 B：预约提交）
 * <p>
 * GET：带 resourceId 展示预约表单（默认填好明天同一时段，减少手输）；
 * POST：把资源 ID、起止时间、备注交给 {@link ReserveController}，
 * 时间冲突、状态机、资源占用等规则全在原业务层，这里只做表单层面的必填校验与回显。
 */
@WebServlet(name = "reserveSubmitServlet", urlPatterns = "/student/reserve")
public class ReserveSubmitServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VIEW_FORM = "student/reserve-form.jsp";
    private static final String PATH_MY_RESERVES = "/student/my-reserves";

    private final transient ReserveController reserveController = new ReserveController();
    private final transient ResourceController resourceController = new ResourceController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String resourceId = WebSupport.trim(request.getParameter("resourceId"));
        Result<CampusResource> resourceResult = resourceController.findById(resourceId);
        if (!resourceResult.isSuccess()) {
            WebSupport.flashError(request, resourceResult.getMsg());
            WebSupport.redirect(request, response, "/student/resources");
            return;
        }
        request.setAttribute("resource", resourceResult.getData());
        if (request.getAttribute("startTime") == null) {
            // 默认值：明天 09:00 - 11:00，仅用于减少手输，用户可改
            LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS)
                    .withHour(9).withMinute(0);
            request.setAttribute("startTime", toInputValue(start));
            request.setAttribute("endTime", toInputValue(start.plusHours(2)));
        }
        WebSupport.forward(request, response, VIEW_FORM);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = WebSupport.currentUser(request);
        String resourceId = WebSupport.trim(request.getParameter("resourceId"));
        String startTime = WebSupport.trim(request.getParameter("startTime"));
        String endTime = WebSupport.trim(request.getParameter("endTime"));
        String remark = WebSupport.trim(request.getParameter("remark"));

        Result<ReserveRecord> result = reserveController.submitReserve(
                resourceId, startTime, endTime, remark, currentUser);

        if (result.isSuccess()) {
            WebSupport.flashMessage(request, result.getMsg() + "（预约单号：" + result.getData().getRecordId() + "）");
            WebSupport.redirect(request, response, PATH_MY_RESERVES);
            return;
        }

        // 失败：回填用户输入并停留在表单页
        Result<CampusResource> resourceResult = resourceController.findById(resourceId);
        if (resourceResult.isSuccess()) {
            request.setAttribute("resource", resourceResult.getData());
        }
        request.setAttribute("error", result.getMsg());
        request.setAttribute("startTime", startTime);
        request.setAttribute("endTime", endTime);
        request.setAttribute("remark", remark);
        WebSupport.forward(request, response, VIEW_FORM);
    }

    /** LocalDateTime → datetime-local 输入框需要的值（yyyy-MM-ddTHH:mm） */
    private String toInputValue(LocalDateTime time) {
        return time.withSecond(0).withNano(0).toString();
    }
}
