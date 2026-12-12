<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="可预约资源"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>可预约资源</h1>
    <form class="search" method="get" action="${ctx}/student/resources">
        <input type="text" name="keyword" value="${keyword}" placeholder="按资源名称搜索">
        <button type="submit" class="btn">搜索</button>
        <c:if test="${not empty keyword}">
            <a class="btn-link" href="${ctx}/student/resources">清空</a>
        </c:if>
    </form>
</div>

<c:choose>
    <c:when test="${empty resources}">
        <div class="empty">暂无符合条件的资源。${not empty keyword ? '换个关键词试试。' : ''}</div>
    </c:when>
    <c:otherwise>
        <table class="grid">
            <thead>
            <tr>
                <th>资源名称</th>
                <th>类型</th>
                <th>位置</th>
                <th>状态</th>
                <th>简介</th>
                <th class="col-action">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${resources}">
                <tr>
                    <td>${item.name}</td>
                    <td>${item.type}</td>
                    <td>${item.location}</td>
                    <td><span class="tag ${item.status}">${item.status.label}</span></td>
                    <td class="muted">${item.description}</td>
                    <td class="col-action">
                        <c:choose>
                            <c:when test="${item.status eq 'AVAILABLE'}">
                                <a class="btn small" href="${ctx}/student/reserve?resourceId=${item.id}">预约</a>
                            </c:when>
                            <c:otherwise>
                                <span class="muted">不可预约</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
