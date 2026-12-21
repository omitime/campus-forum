<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="msg-pagehead">
    <a class="back-link" href="${ctx}/message">返回消息通知</a>
    <h1>私信 · <c:out value="${peerName}"/></h1>
</div>

<div class="chat-list">
    <c:forEach items="${messages}" var="m">
        <div class="chat-row ${m.fromUserId == sessionScope.loginUser.id ? 'me' : 'peer'}">
            <div class="chat-bubble"><c:out value="${m.content}"/></div>
            <div class="chat-time"><fmt:formatDate value="${m.createdAt}" pattern="MM-dd HH:mm"/></div>
        </div>
    </c:forEach>
</div>

<c:if test="${not empty error}">
    <div class="alert alert-error"><c:out value="${error}"/></div>
</c:if>

<form class="chat-form" method="post" action="${ctx}/message/send">
    <input type="hidden" name="peerId" value="${peerId}">
    <input class="input" type="text" name="content" maxlength="1000" required
           placeholder="发消息…" value="<c:out value='${content}'/>">
    <button class="btn btn-primary" type="submit">发送</button>
</form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
