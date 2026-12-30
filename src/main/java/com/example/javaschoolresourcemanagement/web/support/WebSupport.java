package com.example.javaschoolresourcemanagement.web.support;

import com.example.javaschoolresourcemanagement.entity.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Web 视图层公共工具（任务 20 方案 B）
 * <p>
 * 只做「与 HTTP 相关」的杂事：取当前登录用户、页面跳转、一次性提示消息（flash）、
 * 参数清洗。这里不出现任何业务规则，业务一律交给 controller 包中的既有 Controller。
 *
 * @author 12421
 */
public final class WebSupport {

    /** Session 中保存登录用户的键 */
    public static final String SESSION_USER = "currentUser";
    /** 一次性成功提示 */
    public static final String FLASH_MESSAGE = "flashMessage";
    /** 一次性失败提示 */
    public static final String FLASH_ERROR = "flashError";

    /** 视图根目录（JSP 放在 WEB-INF 下，浏览器无法直接访问，只能由 Servlet 转发） */
    public static final String VIEW_PREFIX = "/WEB-INF/views/";

    /** 管理员角色标识（统一取自 {@link User#ROLE_ADMIN}，避免多处各写一份字符串） */
    public static final String ROLE_ADMIN = User.ROLE_ADMIN;

    private WebSupport() {
    }

    /** 取当前登录用户，未登录返回 null */
    public static User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(SESSION_USER);
        return user instanceof User ? (User) user : null;
    }

    /** 是否已登录且为管理员 */
    public static boolean isAdmin(HttpServletRequest request) {
        User user = currentUser(request);
        return user != null && ROLE_ADMIN.equals(user.getRole());
    }

    /** 写入一条一次性成功提示（下次页面渲染后自动清除） */
    public static void flashMessage(HttpServletRequest request, String message) {
        request.getSession().setAttribute(FLASH_MESSAGE, message);
    }

    /** 写入一条一次性失败提示 */
    public static void flashError(HttpServletRequest request, String message) {
        request.getSession().setAttribute(FLASH_ERROR, message);
    }

    /** 把 session 中的一次性提示搬到 request 域，供 JSP 渲染（由 FlashMessageFilter 统一调用） */
    public static void moveFlashToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        Object message = session.getAttribute(FLASH_MESSAGE);
        if (message != null) {
            request.setAttribute(FLASH_MESSAGE, message);
            session.removeAttribute(FLASH_MESSAGE);
        }
        Object error = session.getAttribute(FLASH_ERROR);
        if (error != null) {
            request.setAttribute(FLASH_ERROR, error);
            session.removeAttribute(FLASH_ERROR);
        }
    }

    /** 转发到 WEB-INF 下的 JSP 视图 */
    public static void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(VIEW_PREFIX + view);
        dispatcher.forward(request, response);
    }

    /** 重定向到应用内路径（自动补上 contextPath，避免硬编码项目名） */
    public static void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /** 去掉首尾空白，null 安全 */
    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    /** 参数是否为空 */
    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
