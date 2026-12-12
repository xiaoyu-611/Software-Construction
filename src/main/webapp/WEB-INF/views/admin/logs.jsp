<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="操作日志"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>操作日志</h1>
    <form class="search" method="get" action="${ctx}/admin/logs">
        <input type="text" name="username" value="${username}" placeholder="按操作人账号筛选">
        <button type="submit" class="btn">查询</button>
        <c:if test="${not empty username}">
            <a class="btn-link" href="${ctx}/admin/logs">查看全部</a>
        </c:if>
    </form>
</div>

<p class="hint">日志由自定义注解 @OperationLog + 反射切面自动采集，8 个字段落盘，异步写文件不阻塞业务线程。</p>

<c:choose>
    <c:when test="${empty logs}">
        <div class="empty">暂无日志记录。</div>
    </c:when>
    <c:otherwise>
        <table class="grid">
            <thead>
            <tr>
                <th>时间</th>
                <th>操作人</th>
                <th>操作</th>
                <th>方法</th>
                <th>入参</th>
                <th>结果</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="log" items="${logs}">
                <tr>
                    <td class="mono">${log.operateTime.toLocalDate()} ${log.operateTime.toLocalTime()}</td>
                    <td>${log.username}</td>
                    <td>${log.operationDesc}</td>
                    <td class="mono">${log.methodFullName}</td>
                    <td class="muted mono">${log.params}</td>
                    <td class="muted">
                            ${log.resultInfo}
                        <c:if test="${not empty log.exceptionMsg}">
                            <br><span class="danger-text">异常：${log.exceptionMsg}</span>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
