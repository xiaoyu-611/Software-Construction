package com.example.javaschoolresourcemanagement.web.filter;

import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

/**
 * 一次性提示消息过滤器（任务 20 方案 B）
 * <p>
 * 采用「POST 处理完 → 重定向到 GET 页面」的方式避免表单重复提交，
 * 提示语放在 session 里，进入下一次请求时搬到 request 域并清除，
 * 保证刷新页面不会重复弹出「操作成功」。
 *
 * @author 12421
 */
@WebFilter(filterName = "flashMessageFilter", urlPatterns = "/*")
public class FlashMessageFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // 无需初始化参数
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest httpRequest) {
            WebSupport.moveFlashToRequest(httpRequest);
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
