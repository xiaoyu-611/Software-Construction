package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.UserController;
import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Serial;

/**
 * 注册 Servlet（任务 20 方案 B）
 * <p>
 * 只负责收集账号密码、回显错误，账号唯一性、密码长度等规则由 Service / Controller 校验。
 *
 * @author 12421
 */
@WebServlet(name = "registerServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_REGISTER = "register.jsp";

    private final transient UserController userController = new UserController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        WebSupport.forward(request, response, VIEW_REGISTER);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebSupport.trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (password != null && !password.equals(confirmPassword)) {
            request.setAttribute("error", "两次输入的密码不一致！");
            request.setAttribute("username", username);
            WebSupport.forward(request, response, VIEW_REGISTER);
            return;
        }

        Result<User> result = userController.register(username, password);
        if (!result.isSuccess()) {
            request.setAttribute("error", result.getMsg());
            request.setAttribute("username", username);
            WebSupport.forward(request, response, VIEW_REGISTER);
            return;
        }

        WebSupport.flashMessage(request, "注册成功，请使用新账号登录。");
        WebSupport.redirect(request, response, "/login");
    }
}
