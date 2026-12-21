<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<% request.setAttribute("pageTitle", "服务器错误"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="error-page">
    <div class="error-code">500</div>
    <h1>服务器开小差了</h1>
    <p>请稍后重试，或返回首页。</p>
    <a class="btn btn-primary" href="${ctx}/home">返回版块广场</a>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
