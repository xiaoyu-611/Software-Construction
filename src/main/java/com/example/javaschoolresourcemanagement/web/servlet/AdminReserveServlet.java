package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.entity.ReserveRecord;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.io.Serial;

/**
 * 管理员预约审核 Servlet（任务 20 方案 B）
 * <p>
 * GET：scope=pending 看待审核（默认），scope=all 看全部记录；
 * POST 由 {@link AdminAuditServlet} 处理，本类只读不写。
 *
 * @author 12421
 */
@WebServlet(name = "adminReserveServlet", urlPatterns = "/admin/reserves")
public class AdminReserveServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_RESERVES = "admin/reserves.jsp";
    private static final String SCOPE_ALL = "all";

    private final transient ReserveController reserveController = new ReserveController();
    private final transient ResourceController resourceController = new ResourceController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = WebSupport.currentUser(request);
        String scope = WebSupport.trim(request.getParameter("scope"));
        boolean all = SCOPE_ALL.equalsIgnoreCase(scope);

        Result<List<ReserveRecord>> result = all
                ? reserveController.queryAllReservations()
                : reserveController.queryPendingReservations(currentUser);

        if (result.isSuccess()) {
            request.setAttribute("records", result.getData());
            Result<Map<String, String>> nameResult = resourceController.resourceNameMap();
            if (nameResult.isSuccess()) {
                request.setAttribute("resourceNames", nameResult.getData());
            }
        } else {
            request.setAttribute("error", result.getMsg());
        }
        request.setAttribute("scope", all ? SCOPE_ALL : "pending");
        WebSupport.forward(request, response, VIEW_RESERVES);
    }
}
