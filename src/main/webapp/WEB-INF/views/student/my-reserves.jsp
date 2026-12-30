<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="我的预约"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>我的预约</h1>
    <a class="btn-link" href="${ctx}/student/resources">去预约资源</a>
</div>

<c:choose>
    <c:when test="${empty records}">
        <div class="empty">你还没有提交过预约。</div>
    </c:when>
    <c:otherwise>
        <table class="grid">
            <thead>
            <tr>
                <th>预约单号</th>
                <th>资源名称</th>
                <th>开始时间</th>
                <th>结束时间</th>
                <th>状态</th>
                <th>备注 / 驳回原因</th>
                <th class="col-action">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${records}">
                <tr>
                    <td class="mono">${item.recordId}</td>
                    <td>${empty resourceNames[item.resourceId] ? item.resourceId : resourceNames[item.resourceId]}</td>
                    <td>${item.reserveStartTime.toLocalDate()} ${item.reserveStartTime.toLocalTime()}</td>
                    <td>${item.reserveEndTime.toLocalDate()} ${item.reserveEndTime.toLocalTime()}</td>
                    <td><span class="tag ${item.status}">${item.status.label}</span></td>
                    <td class="muted">
                        <c:choose>
                            <c:when test="${item.status eq 'REJECT'}">${item.rejectReason}</c:when>
                            <c:otherwise>${empty item.remark ? '—' : item.remark}</c:otherwise>
                        </c:choose>
                    </td>
                    <td class="col-action">
                        <c:choose>
                            <c:when test="${item.status eq 'PENDING' or item.status eq 'PASS'}">
                                <form method="post" action="${ctx}/student/cancel" class="inline"
                                      onsubmit="return confirm('确定取消这条预约吗？');">
                                    <input type="hidden" name="recordId" value="${item.recordId}">
                                    <button type="submit" class="btn small danger">取消</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <span class="muted">已终态</span>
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
