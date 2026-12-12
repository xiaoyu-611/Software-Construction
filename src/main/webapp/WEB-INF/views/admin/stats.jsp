<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="统计报表"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>统计报表</h1>
    <span class="hint">数据由 Stream 管道实时聚合，后台线程池异步计算。</span>
</div>

<section class="card">
    <h2 class="card-title">① 资源预约统计</h2>
    <c:choose>
        <c:when test="${not empty resourceStatError}"><div class="empty">${resourceStatError}</div></c:when>
        <c:when test="${empty resourceStats}"><div class="empty">暂无数据</div></c:when>
        <c:otherwise>
            <table class="grid">
                <thead>
                <tr><th>资源</th><th>总申请</th><th>通过</th><th>驳回</th><th>取消</th><th>通过率</th></tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${resourceStats}">
                    <tr>
                        <td>${row.resourceName}</td>
                        <td>${row.totalApplyCount}</td>
                        <td>${row.passCount}</td>
                        <td>${row.rejectCount}</td>
                        <td>${row.cancelCount}</td>
                        <td><fmt:formatNumber value="${row.passRate * 100}" maxFractionDigits="1"/>%</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <h2 class="card-title">② 热门资源 TOP10</h2>
    <c:choose>
        <c:when test="${not empty hotStatError}"><div class="empty">${hotStatError}</div></c:when>
        <c:when test="${empty hotStats}"><div class="empty">暂无数据</div></c:when>
        <c:otherwise>
            <table class="grid">
                <thead>
                <tr><th>排名</th><th>资源</th><th>通过次数</th><th>总申请</th></tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${hotStats}" varStatus="loop">
                    <tr>
                        <td>${loop.index + 1}</td>
                        <td>${row.resourceName}</td>
                        <td>${row.passCount}</td>
                        <td>${row.totalApplyCount}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <h2 class="card-title">③ 用户预约统计</h2>
    <c:choose>
        <c:when test="${not empty userStatError}"><div class="empty">${userStatError}</div></c:when>
        <c:when test="${empty userStats}"><div class="empty">暂无数据</div></c:when>
        <c:otherwise>
            <table class="grid">
                <thead>
                <tr><th>申请人</th><th>总提交</th><th>通过</th><th>驳回</th></tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${userStats}">
                    <tr>
                        <td>${row.applicantUsername}</td>
                        <td>${row.totalApplyCount}</td>
                        <td>${row.passCount}</td>
                        <td>${row.rejectCount}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <h2 class="card-title">④ 全局预约状态汇总</h2>
    <c:choose>
        <c:when test="${not empty statusError}"><div class="empty">${statusError}</div></c:when>
        <c:when test="${empty statusSummary}"><div class="empty">暂无数据</div></c:when>
        <c:otherwise>
            <table class="grid narrow">
                <thead>
                <tr><th>状态</th><th>预约数量</th></tr>
                </thead>
                <tbody>
                <c:forEach var="entry" items="${statusSummary}">
                    <tr>
                        <td>${entry.key.label}</td>
                        <td>${entry.value}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
