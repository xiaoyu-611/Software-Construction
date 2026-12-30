package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ResourceController;
import com.example.javaschoolresourcemanagement.entity.CampusResource;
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
 * 学生端资源列表 Servlet（任务 20 方案 B：资源查看）
 * <p>
 * 无关键词时列出全部「可预约」资源，有关键词时按名称模糊查询；
 * 数据全部来自既有的 {@link ResourceController}，页面只负责渲染表格。
 *
 * @author 12421
 */
@WebServlet(name = "resourceListServlet", urlPatterns = "/student/resources")
public class ResourceListServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_RESOURCES = "student/resources.jsp";

    private final transient ResourceController resourceController = new ResourceController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebSupport.trim(request.getParameter("keyword"));
        Result<List<CampusResource>> result = keyword.isEmpty()
                ? resourceController.listAvailable()
                : resourceController.searchByName(keyword);

        if (result.isSuccess()) {
            request.setAttribute("resources", result.getData());
        } else {
            request.setAttribute("error", result.getMsg());
        }
        request.setAttribute("keyword", keyword);
        WebSupport.forward(request, response, VIEW_RESOURCES);
    }
}
