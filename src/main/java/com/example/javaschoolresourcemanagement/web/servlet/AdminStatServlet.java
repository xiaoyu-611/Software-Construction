package com.example.javaschoolresourcemanagement.web.servlet;

import com.example.javaschoolresourcemanagement.common.Result;
import com.example.javaschoolresourcemanagement.controller.ReserveController;
import com.example.javaschoolresourcemanagement.web.support.WebSupport;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Serial;

/**
 * 管理员统计报表 Servlet（任务 20 方案 B）
 * <p>
 * 一次请求聚齐四张报表：资源预约统计、热度 TOP10、用户预约统计、全局状态汇总。
 * 统计逻辑仍是任务 14 的 Stream 管道 + 任务 17 的线程池异步聚合，
 * 本类只把 Result 里的数据放进 request 域交给 JSP 渲染。
 *
 * @author 12421
 */
@WebServlet(name = "adminStatServlet", urlPatterns = "/admin/stats")
public class AdminStatServlet extends HttpServlet {

    @Serial

    private static final long serialVersionUID = 1L;

    private static final String VIEW_STATS = "admin/stats.jsp";
    private static final String TOP_N = "10";

    private final transient ReserveController reserveController = new ReserveController();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        putResult(request, "resourceStats", reserveController.statByResource(), "resourceStatError");
        putResult(request, "hotStats", reserveController.topHotResources(TOP_N), "hotStatError");
        putResult(request, "userStats", reserveController.statByUser(), "userStatError");
        putResult(request, "statusSummary", reserveController.statusSummary(), "statusError");
        WebSupport.forward(request, response, VIEW_STATS);
    }

    /** 成功放数据、失败放提示，让 JSP 里不出现业务判断 */
    private <T> void putResult(HttpServletRequest request, String dataKey, Result<T> result, String errorKey) {
        if (result.isSuccess()) {
            request.setAttribute(dataKey, result.getData());
        } else {
            request.setAttribute(errorKey, result.getMsg());
        }
    }
}
