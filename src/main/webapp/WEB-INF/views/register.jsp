<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="注册"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="auth-wrap single">
    <section class="card auth-card">
        <h1>注册新账号</h1>
        <p class="hint">注册后默认是学生角色，可提交预约；管理员账号由系统内置。</p>
        <form method="post" action="${ctx}/register" autocomplete="off">
            <label>账号
                <input type="text" name="username" value="${username}" placeholder="请输入账号" required>
            </label>
            <label>密码
                <input type="password" name="password" placeholder="至少 6 位" required minlength="6">
            </label>
            <label>确认密码
                <input type="password" name="confirmPassword" placeholder="再次输入密码" required minlength="6">
            </label>
            <button type="submit" class="btn primary">注册</button>
        </form>
        <p class="switch">已有账号？<a href="${ctx}/login">返回登录</a></p>
    </section>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
