<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="auth-wrap">
    <div class="auth-card">
        <p class="auth-kicker">JOIN US</p>
        <h1>注册校园论坛账号</h1>
        <p class="muted">注册后即为普通学生用户，可发帖、回帖。</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${ctx}/auth/register">
            <div class="form-group">
                <label for="username">用户名</label>
                <input id="username" class="input" type="text" name="username" maxlength="20"
                       value="${fn:escapeXml(empty username ? '' : username)}"
                       placeholder="3-20 位字母、数字或下划线" autofocus required>
            </div>
            <div class="form-group">
                <label for="nickname">昵称</label>
                <input id="nickname" class="input" type="text" name="nickname" maxlength="20"
                       value="${fn:escapeXml(empty nickname ? '' : nickname)}"
                       placeholder="在论坛里显示的名字" required>
            </div>
            <div class="form-group">
                <label for="password">密码</label>
                <input id="password" class="input" type="password" name="password" maxlength="20"
                       placeholder="6-20 位密码" required>
            </div>
            <div class="form-group">
                <label for="confirmPassword">确认密码</label>
                <input id="confirmPassword" class="input" type="password" name="confirmPassword" maxlength="20"
                       placeholder="再输入一次密码" required>
            </div>
            <button class="btn btn-primary btn-block" type="submit">注册</button>
        </form>

        <p class="auth-foot">已有账号？ <a href="${ctx}/auth/login">去登录</a></p>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
