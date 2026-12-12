<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
    任务 20 方案 B：Web 视图入口。
    根路径不做任何业务处理，统一交给 /login；已登录时 LoginServlet 会自动按角色分流到对应工作台。
--%>
<c:redirect url="/login"/>
