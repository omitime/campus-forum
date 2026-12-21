<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="auth-wrap">
    <div class="auth-card">
        <p class="auth-kicker">WELCOME</p>
        <h1>登录校园论坛社区</h1>
        <p class="muted">登录后即可发帖、回帖，参与版块讨论。</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${ctx}/auth/login">
            <input type="hidden" name="redirect" value="${fn:escapeXml(param.redirect)}">
            <div class="form-group">
                <label for="username">用户名</label>
                <input id="username" class="input" type="text" name="username"
                       value="${fn:escapeXml(empty username ? '' : username)}"
                       placeholder="请输入用户名" autofocus required>
            </div>
            <div class="form-group">
                <label for="password">密码</label>
                <input id="password" class="input" type="password" name="password"
                       placeholder="请输入密码" required>
            </div>
            <button class="btn btn-primary btn-block" type="submit">登录</button>
        </form>

        <p class="auth-foot">还没有账号？ <a href="${ctx}/auth/register">立即注册</a></p>

        <div class="demo-box">
            <strong>演示账号</strong><br>
            学生：<code>xiaoli</code> / <code>123456</code><br>
            管理员：<code>admin</code> / <code>admin123</code>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
