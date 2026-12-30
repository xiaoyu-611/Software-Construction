package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Serial;

/**
 * 取消预约 Servlet（任务 20 方案 B）
 * <p>
 * 只有「待审核 / 已通过」可取消，判断仍在业务层（ReserveStatus.isCancelable），
 * 这里只转发并回显提示，属于典型的「视图层不加业务规则」。
 *
 * @author 12421
 */
@WebServlet(name = "cancelReserveServlet", urlPatterns = "/student/cancel")
public class CancelReserveServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String PATH_MY_RESERVES = "/student/my-reserves";

    private final transient ReserveController reserveController = new ReserveController();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = WebSupport.currentUser(request);
        String recordId = WebSupport.trim(request.getParameter("recordId"));

        Result<Void> result = reserveController.cancelReserve(recordId, currentUser);
        if (result.isSuccess()) {
            WebSupport.flashMessage(request, result.getMsg());
        } else {
            WebSupport.flashError(request, result.getMsg());
        }
        WebSupport.redirect(request, response, PATH_MY_RESERVES);
    }
}
