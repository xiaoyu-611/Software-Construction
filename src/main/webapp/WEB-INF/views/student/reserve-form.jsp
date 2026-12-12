<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="提交预约"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-head">
    <h1>提交预约申请</h1>
    <a class="btn-link" href="${ctx}/student/resources">返回资源列表</a>
</div>

<section class="card">
    <h2 class="card-title">${resource.name}</h2>
    <p class="meta">
        类型：${resource.type} ·
        位置：${resource.location} ·
        状态：<span class="tag ${resource.status}">${resource.status.label}</span>
    </p>
    <p class="muted">${resource.description}</p>

    <form method="post" action="${ctx}/student/reserve" class="form">
        <input type="hidden" name="resourceId" value="${resource.id}">
        <label>预约开始时间
            <input type="datetime-local" name="startTime" value="${startTime}" required>
        </label>
        <label>预约结束时间
            <input type="datetime-local" name="endTime" value="${endTime}" required>
        </label>
        <label>备注（可空）
            <input type="text" name="remark" value="${remark}" placeholder="例如：小组讨论使用">
        </label>
        <button type="submit" class="btn primary">提交预约申请</button>
    </form>
    <p class="hint">提交后状态为「待审核」，由管理员通过或驳回；已通过的预约会占用资源。</p>
</section>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
