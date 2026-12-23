<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="msg-page-title">
    <h1>消息通知</h1>
</div>

<div class="msg-cats">
    <a class="msg-cat" href="${ctx}/message/likes">
        <span class="msg-cat-icon msg-cat-like">赞</span>
        <span class="msg-cat-name">点赞</span>
        <c:if test="${likeUnread > 0}"><span class="msg-cat-badge">${likeUnread}</span></c:if>
    </a>
    <a class="msg-cat" href="${ctx}/message/comments">
        <span class="msg-cat-icon msg-cat-comment">评</span>
        <span class="msg-cat-name">评论</span>
        <c:if test="${commentUnread > 0}"><span class="msg-cat-badge">${commentUnread}</span></c:if>
    </a>
    <a class="msg-cat" href="${ctx}/message/watches">
        <span class="msg-cat-icon msg-cat-eye">眼</span>
        <span class="msg-cat-name">插眼</span>
        <c:if test="${watchUnread > 0}"><span class="msg-cat-badge">${watchUnread}</span></c:if>
    </a>
    <a class="msg-cat" href="${ctx}/message/system">
        <span class="msg-cat-icon msg-cat-sys">通</span>
        <span class="msg-cat-name">系统通知</span>
        <c:if test="${systemUnread > 0}"><span class="msg-cat-badge">${systemUnread}</span></c:if>
    </a>
</div>

<div class="section-head msg-section-head">
    <h2>私信</h2>
    <c:if test="${unreadPrivate > 0}">
        <a class="link-more" href="${ctx}/message/readAllPrivate">全部已读</a>
    </c:if>
</div>

<c:choose>
    <c:when test="${empty conversations}">
        <div class="empty-state">还没有私信。</div>
    </c:when>
    <c:otherwise>
        <div class="conv-list">
            <c:forEach items="${conversations}" var="c">
                <a class="conv-card" href="${ctx}/message/chat?peerId=${c.peerId}">
                    <span class="conv-avatar">${c.avatarText}<c:if test="${c.unreadCount > 0}"><span class="conv-badge">${c.unreadCount}</span></c:if></span>
                    <span class="conv-main">
                        <span class="conv-row">
                            <span class="conv-name"><c:out value="${c.peerName}"/></span>
                            <span class="conv-time"><c:out value="${c.timeText}"/></span>
                        </span>
                        <span class="conv-last"><c:out value="${c.lastText}"/></span>
                    </span>
                </a>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<div class="msg-end">没有更多了</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
