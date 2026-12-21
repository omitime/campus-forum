<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<% request.setAttribute("pageTitle", "页面不存在"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="error-page">
    <div class="error-code">404</div>
    <h1>页面不存在</h1>
    <p>你访问的页面或帖子可能已被删除。</p>
    <a class="btn btn-primary" href="${ctx}/home">返回版块广场</a>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
