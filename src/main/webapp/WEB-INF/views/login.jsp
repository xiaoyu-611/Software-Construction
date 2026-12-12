<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="登录"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="auth-wrap">
    <section class="card auth-card">
        <h1>登录</h1>
        <p class="hint">学生与管理员共用同一入口，登录后按角色进入不同工作台。</p>
        <form method="post" action="${ctx}/login" autocomplete="off">
            <label>账号
                <input type="text" name="username" value="${username}" placeholder="请输入账号" required>
            </label>
            <label>密码
                <input type="password" name="password" placeholder="请输入密码" required>
            </label>
            <button type="submit" class="btn primary">登录</button>
        </form>
        <p class="switch">还没有账号？<a href="${ctx}/register">立即注册</a></p>
    </section>
    <aside class="card tips">
        <h2>演示账号</h2>
        <ul>
            <li>管理员：<code>12421</code> / <code>123456</code></li>
            <li>学生：<code>1</code> / <code>123456</code></li>
        </ul>
        <p class="hint">Web 视图复用控制台版本的全部业务代码：登录、资源、预约、审核、统计、日志。</p>
    </aside>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
