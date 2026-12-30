package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.io.Serial;

/**
 * 管理员资源管理 Servlet（任务 20 方案 B）
 * <p>
 * GET：资源列表（可按名称筛选）；POST：新增或删除资源。
 * 删除时的「存在已通过预约则拒绝」等规则全部在 Service 中，这里仅转发与提示。
 *
 * @author 12421
 */
@WebServlet(name = "adminResourceServlet", urlPatterns = "/admin/resources")
public class AdminResourceServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_RESOURCES = "admin/resources.jsp";
    private static final String ACTION_ADD = "add";
    private static final String ACTION_DELETE = "delete";

    private final transient ResourceController resourceController = new ResourceController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebSupport.trim(request.getParameter("keyword"));
        User currentUser = WebSupport.currentUser(request);
        Result<List<CampusResource>> result = keyword.isEmpty()
                ? resourceController.listAll(currentUser)
                : resourceController.searchByName(keyword);

        if (result.isSuccess()) {
            request.setAttribute("resources", result.getData());
        } else {
            request.setAttribute("error", result.getMsg());
        }
        request.setAttribute("keyword", keyword);
        WebSupport.forward(request, response, VIEW_RESOURCES);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User currentUser = WebSupport.currentUser(request);
        String action = WebSupport.trim(request.getParameter("action"));
        Result<?> result;

        if (ACTION_ADD.equals(action)) {
            result = resourceController.addResource(
                    WebSupport.trim(request.getParameter("name")),
                    WebSupport.trim(request.getParameter("type")),
                    WebSupport.trim(request.getParameter("location")),
                    WebSupport.trim(request.getParameter("description")),
                    currentUser);
        } else if (ACTION_DELETE.equals(action)) {
            result = resourceController.deleteResource(WebSupport.trim(request.getParameter("resourceId")), currentUser);
        } else {
            WebSupport.flashError(request, "未知的资源操作：" + action);
            WebSupport.redirect(request, response, "/admin/resources");
            return;
        }

        if (result.isSuccess()) {
            WebSupport.flashMessage(request, result.getMsg());
        } else {
            WebSupport.flashError(request, result.getMsg());
        }
        WebSupport.redirect(request, response, "/admin/resources");
    }
}
