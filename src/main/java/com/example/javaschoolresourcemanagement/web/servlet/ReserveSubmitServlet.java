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
import java.io.Serial;

/**
 * 提交预约 Servlet（任务 20 方案 B：预约提交）
 * <p>
 * GET：带 resourceId 展示预约表单（默认填好明天同一时段，减少手输）；
 * POST：把资源 ID、起止时间、备注交给 {@link ReserveController}，
 * 时间冲突、状态机、资源占用等规则全在原业务层，这里只做表单层面的必填校验与回显。
 *
 * @author 12421
 */
@WebServlet(name = "reserveSubmitServlet", urlPatterns = "/student/reserve")
public class ReserveSubmitServlet extends HttpServlet {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final String VIEW_FORM = "student/reserve-form.jsp";
    private static final String PATH_MY_RESERVES = "/student/my-reserves";

    /*
     * 表单字段名与视图属性名：必须与 reserve-form.jsp 里的 input name / EL 表达式完全一致，
     * 集中定义后改名只改一处，避免手写字符串拼错导致参数静默取不到值。
     */
    /** 资源编号：GET/POST 请求参数名 */
    private static final String PARAM_RESOURCE_ID = "resourceId";
    /** 开始时间：请求参数名，同时作为回显属性名 */
    private static final String PARAM_START_TIME = "startTime";
    /** 结束时间：请求参数名，同时作为回显属性名 */
    private static final String PARAM_END_TIME = "endTime";
    /** 备注：请求参数名，同时作为回显属性名 */
    private static final String PARAM_REMARK = "remark";
    /** 视图属性：当前资源对象 */
    private static final String ATTR_RESOURCE = "resource";
    /** 视图属性：失败提示语 */
    private static final String ATTR_ERROR = "error";

    private final transient ReserveController reserveController = new ReserveController();
    private final transient ResourceController resourceController = new ResourceController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String resourceId = WebSupport.trim(request.getParameter(PARAM_RESOURCE_ID));
        Result<CampusResource> resourceResult = resourceController.findById(resourceId);
        if (!resourceResult.isSuccess()) {
            WebSupport.flashError(request, resourceResult.getMsg());
            WebSupport.redirect(request, response, "/student/resources");
            return;
        }
        request.setAttribute(ATTR_RESOURCE, resourceResult.getData());
        if (request.getAttribute(PARAM_START_TIME) == null) {
            // 默认值：明天 09:00 - 11:00，仅用于减少手输，用户可改
            LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS)
                    .withHour(9).withMinute(0);
            request.setAttribute(PARAM_START_TIME, toInputValue(start));
            request.setAttribute(PARAM_END_TIME, toInputValue(start.plusHours(2)));
        }
        WebSupport.forward(request, response, VIEW_FORM);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = WebSupport.currentUser(request);
        String resourceId = WebSupport.trim(request.getParameter(PARAM_RESOURCE_ID));
        String startTime = WebSupport.trim(request.getParameter(PARAM_START_TIME));
        String endTime = WebSupport.trim(request.getParameter(PARAM_END_TIME));
        String remark = WebSupport.trim(request.getParameter(PARAM_REMARK));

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
            request.setAttribute(ATTR_RESOURCE, resourceResult.getData());
        }
        request.setAttribute(ATTR_ERROR, result.getMsg());
        request.setAttribute(PARAM_START_TIME, startTime);
        request.setAttribute(PARAM_END_TIME, endTime);
        request.setAttribute(PARAM_REMARK, remark);
        WebSupport.forward(request, response, VIEW_FORM);
    }

    /** LocalDateTime → datetime-local 输入框需要的值（yyyy-MM-ddTHH:mm） */
    private String toInputValue(LocalDateTime time) {
        return time.withSecond(0).withNano(0).toString();
    }
}
