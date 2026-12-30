<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="预约审核"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>预约审核</h1>
    <div class="tabs">
        <a class="${scope eq 'pending' ? 'active' : ''}" href="${ctx}/admin/reserves?scope=pending">待审核</a>
        <a class="${scope eq 'all' ? 'active' : ''}" href="${ctx}/admin/reserves?scope=all">全部记录</a>
    </div>
</div>

<c:choose>
    <c:when test="${empty records}">
        <div class="empty">${scope eq 'pending' ? '当前没有待审核的预约。' : '系统中还没有任何预约记录。'}</div>
    </c:when>
    <c:otherwise>
        <table class="grid">
            <thead>
            <tr>
                <th>预约单号</th>
                <th>申请人</th>
                <th>资源 ID</th>
                <th>资源名称</th>
                <th>预约时段</th>
                <th>状态</th>
                <th>备注 / 驳回原因</th>
                <th class="col-action">审核操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${records}">
                <tr>
                    <td class="mono">${item.recordId}</td>
                    <td>${item.applicantUsername}</td>
                    <td class="mono">${item.resourceId}</td>
                    <td>${empty resourceNames[item.resourceId] ? item.resourceId : resourceNames[item.resourceId]}</td>
                    <td>${item.reserveStartTime.toLocalDate()} ${item.reserveStartTime.toLocalTime()}
                        ~ ${item.reserveEndTime.toLocalDate()} ${item.reserveEndTime.toLocalTime()}</td>
                    <td><span class="tag ${item.status}">${item.status.label}</span></td>
                    <td class="muted">
                        <c:choose>
                            <c:when test="${item.status eq 'REJECT'}">${item.rejectReason}</c:when>
                            <c:otherwise>${empty item.remark ? '—' : item.remark}</c:otherwise>
                        </c:choose>
                    </td>
                    <td class="col-action">
                        <c:choose>
                            <c:when test="${item.status eq 'PENDING'}">
                                <form method="post" action="${ctx}/admin/audit" class="inline">
                                    <input type="hidden" name="action" value="approve">
                                    <input type="hidden" name="recordId" value="${item.recordId}">
                                    <button type="submit" class="btn small primary">通过</button>
                                </form>
                                <form method="post" action="${ctx}/admin/audit" class="inline reject-form">
                                    <input type="hidden" name="action" value="reject">
                                    <input type="hidden" name="recordId" value="${item.recordId}">
                                    <input type="text" name="rejectReason" placeholder="驳回原因" required>
                                    <button type="submit" class="btn small danger">驳回</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <span class="muted">已处理</span>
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
