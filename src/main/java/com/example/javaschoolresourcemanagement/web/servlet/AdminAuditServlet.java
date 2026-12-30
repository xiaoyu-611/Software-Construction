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
 * 管理员审核动作 Servlet（任务 20 方案 B）
 * <p>
 * 一个入口根据 action 参数分发「通过 / 驳回」两个动作：
 * <ul>
 *   <li>action=approve → 调用 approveReserve，资源被占用；</li>
 *   <li>action=reject  → 调用 rejectReserve，必须填写驳回原因。</li>
 * </ul>
 * 状态机合法性由 Service 判断，Servlet 只做参数透传与提示。
 *
 * @author 12421
 */
@WebServlet(name = "adminAuditServlet", urlPatterns = "/admin/audit")
public class AdminAuditServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String PATH_RESERVES = "/admin/reserves";
    private static final String ACTION_APPROVE = "approve";
    private static final String ACTION_REJECT = "reject";

    private final transient ReserveController reserveController = new ReserveController();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = WebSupport.currentUser(request);
        String action = WebSupport.trim(request.getParameter("action"));
        String recordId = WebSupport.trim(request.getParameter("recordId"));
        String rejectReason = WebSupport.trim(request.getParameter("rejectReason"));

        Result<Void> result;
        if (ACTION_APPROVE.equals(action)) {
            result = reserveController.approveReserve(recordId, currentUser);
        } else if (ACTION_REJECT.equals(action)) {
            result = reserveController.rejectReserve(recordId, rejectReason, currentUser);
        } else {
            WebSupport.flashError(request, "未知的审核动作：" + action);
            WebSupport.redirect(request, response, PATH_RESERVES);
            return;
        }

        if (result.isSuccess()) {
            WebSupport.flashMessage(request, result.getMsg());
        } else {
            WebSupport.flashError(request, result.getMsg());
        }
        WebSupport.redirect(request, response, PATH_RESERVES);
    }
}
