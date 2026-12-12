<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty pageTitle ? '校园资源预约系统' : pageTitle} · 校园资源预约系统</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<header class="topbar">
    <div class="brand">校园资源预约系统 <span class="version">V6.0</span></div>
    <nav class="nav">
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <c:choose>
                    <c:when test="${sessionScope.currentUser.role eq 'admin'}">
                        <a href="${ctx}/admin/reserves">预约审核</a>
                        <a href="${ctx}/admin/resources">资源管理</a>
                        <a href="${ctx}/admin/stats">统计报表</a>
                        <a href="${ctx}/admin/logs">操作日志</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${ctx}/student/resources">可预约资源</a>
                        <a href="${ctx}/student/my-reserves">我的预约</a>
                    </c:otherwise>
                </c:choose>
                <span class="who">${sessionScope.currentUser.username}
                    <em>${sessionScope.currentUser.role eq 'admin' ? '管理员' : '学生'}</em></span>
                <a class="btn-link" href="${ctx}/logout">退出</a>
            </c:when>
            <c:otherwise>
                <a href="${ctx}/login">登录</a>
                <a href="${ctx}/register">注册</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>
<main class="page">
    <c:if test="${not empty flashMessage}">
        <div class="alert success">${flashMessage}</div>
    </c:if>
    <c:if test="${not empty flashError}">
        <div class="alert error">${flashError}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>
