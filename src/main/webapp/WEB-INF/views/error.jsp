<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="出错了"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<section class="card">
    <h1>页面暂时不可用</h1>
    <p class="hint">系统已经捕获这次异常，数据没有被破坏。可以返回上一页或重新登录后再试。</p>
    <p class="mono muted">状态码：${pageContext.errorData.statusCode}</p>
    <p class="mono muted">异常类型：${pageContext.errorData.throwable['class'].name}</p>
    <p><a class="btn primary" href="${ctx}/login">返回登录页</a></p>
</section>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
