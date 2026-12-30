package com.example.javaschoolresourcemanagement.web.filter;

import com.example.javaschoolresourcemanagement.entity.User;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 登录与角色校验过滤器（任务 20 方案 B）
 * <ul>
 *   <li>未登录访问 /student/** 或 /admin/** → 跳转登录页；</li>
 *   <li>学生访问 /admin/** → 拒绝并回到学生首页，避免越权。</li>
 * </ul>
 * 角色判断只读 User 的 role 字段，不涉及业务规则。
 *
 * @author 12421
 */
@WebFilter(filterName = "authFilter", urlPatterns = {"/student/*", "/admin/*"})
public class AuthFilter implements Filter {

    private static final String LOGIN_PATH = "/login";
    private static final String STUDENT_HOME = "/student/resources";
    private static final String ADMIN_PREFIX = "/admin";

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化参数
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        User user = WebSupport.currentUser(request);
        if (user == null) {
            WebSupport.flashError(request, "请先登录后再访问该页面。");
            WebSupport.redirect(request, response, LOGIN_PATH);
            return;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith(ADMIN_PREFIX) && !WebSupport.isAdmin(request)) {
            WebSupport.flashError(request, "该功能仅管理员可用。");
            WebSupport.redirect(request, response, STUDENT_HOME);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
