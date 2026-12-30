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
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.Serial;

/**
 * 登录 Servlet（任务 20 方案 B）
 * <p>
 * GET：展示登录页；POST：把账号密码交给既有的 {@link UserController}，
 * 成功后把用户放进 Session 并按角色分流到学生端或管理员端。
 * 这里没有一行业务判断——账号是否存在、密码是否正确全部由 Service 决定。
 *
 * @author 12421
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_LOGIN = "login.jsp";

    /** Controller 无状态，可作为 Servlet 的成员复用 */
    private final transient UserController userController = new UserController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (WebSupport.currentUser(request) != null) {
            WebSupport.redirect(request, response, homePath(request));
            return;
        }
        WebSupport.forward(request, response, VIEW_LOGIN);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebSupport.trim(request.getParameter("username"));
        String password = request.getParameter("password");

        Result<User> result = userController.login(username, password);
        if (!result.isSuccess()) {
            request.setAttribute("error", result.getMsg());
            request.setAttribute("username", username);
            WebSupport.forward(request, response, VIEW_LOGIN);
            return;
        }

        User user = result.getData();
        // 防会话固定攻击：登录成功后换一个新 Session
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(WebSupport.SESSION_USER, user);

        WebSupport.flashMessage(request, "登录成功，欢迎你，" + user.getUsername() + "！");
        WebSupport.redirect(request, response, homePath(request));
    }

    /** 按角色决定登录后的首页 */
    private String homePath(HttpServletRequest request) {
        return WebSupport.isAdmin(request) ? "/admin/reserves" : "/student/resources";
    }
}
