package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.OperationLogController;
import com.example.javaschoolresourcemanagement.entity.OperationLogRecord;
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
 * 管理员操作日志 Servlet（任务 20 方案 B）
 * <p>
 * 支持「查看全部」与「按用户名筛选」两种查询，复用任务 15 的 {@link OperationLogController}，
 * 日志本身由注解 + 反射切面自动写入，Web 层不产生额外日志代码。
 *
 * @author 12421
 */
@WebServlet(name = "adminLogServlet", urlPatterns = "/admin/logs")
public class AdminLogServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_LOGS = "admin/logs.jsp";

    private final transient OperationLogController operationLogController = new OperationLogController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebSupport.trim(request.getParameter("username"));
        Result<List<OperationLogRecord>> result = username.isEmpty()
                ? operationLogController.queryAll()
                : operationLogController.queryByUsername(username);

        if (result.isSuccess()) {
            request.setAttribute("logs", result.getData());
        } else {
            request.setAttribute("error", result.getMsg());
        }
        request.setAttribute("username", username);
        WebSupport.forward(request, response, VIEW_LOGS);
    }
}
