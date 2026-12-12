<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="资源管理"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>资源管理</h1>
    <form class="search" method="get" action="${ctx}/admin/resources">
        <input type="text" name="keyword" value="${keyword}" placeholder="按资源名称搜索">
        <button type="submit" class="btn">搜索</button>
        <c:if test="${not empty keyword}">
            <a class="btn-link" href="${ctx}/admin/resources">清空</a>
        </c:if>
    </form>
</div>

<section class="card">
    <h2 class="card-title">新增资源</h2>
    <form method="post" action="${ctx}/admin/resources" class="form-grid">
        <input type="hidden" name="action" value="add">
        <label>资源名称<input type="text" name="name" required placeholder="例如：物理实验室"></label>
        <label>类型
            <select name="type">
                <option value="教室">教室</option>
                <option value="实验室">实验室</option>
                <option value="设备">设备</option>
                <option value="场地">场地</option>
            </select>
        </label>
        <label>位置<input type="text" name="location" required placeholder="例如：实验楼 A302"></label>
        <label>简介<input type="text" name="description" placeholder="选填"></label>
        <button type="submit" class="btn primary">新增</button>
    </form>
</section>

<c:choose>
    <c:when test="${empty resources}">
        <div class="empty">暂无资源，先在上方新增一条。</div>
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
                        <form method="post" action="${ctx}/admin/resources" class="inline"
                              onsubmit="return confirm('删除后不可恢复，确定删除该资源吗？');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="resourceId" value="${item.id}">
                            <button type="submit" class="btn small danger">删除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
