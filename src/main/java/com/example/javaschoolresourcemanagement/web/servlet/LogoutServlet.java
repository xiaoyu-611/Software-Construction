package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.Serial;

/**
 * 退出登录 Servlet（任务 20 方案 B）
 * <p>
 * 销毁 Session 后回到登录页，同时给一条提示。
 *
 * @author 12421
 */
@WebServlet(name = "logoutServlet", urlPatterns = "/logout")
public class LogoutServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        WebSupport.flashMessage(request, "你已安全退出登录。");
        WebSupport.redirect(request, response, "/login");
    }
}
