<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<% request.setAttribute("pageTitle", "无权限"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="error-page">
    <div class="error-code">403</div>
    <h1>没有权限</h1>
    <p>该操作仅限管理员，或内容的作者本人。</p>
    <a class="btn btn-primary" href="${ctx}/home">返回版块广场</a>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
