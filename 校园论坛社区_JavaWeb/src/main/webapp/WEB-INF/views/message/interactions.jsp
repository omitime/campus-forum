<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="msg-pagehead">
    <a class="back-link" href="${ctx}/message">返回消息通知</a>
    <div class="msg-pagehead-row">
        <h1><c:out value="${noticeName}"/></h1>
        <c:if test="${noticeUnread > 0}">
            <a class="msg-readall" href="${ctx}${readAllUrl}">全部已读</a>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${empty notices}">
        <div class="empty-state">还没有${noticeName}通知。</div>
    </c:when>
    <c:otherwise>
        <div class="comment-notice-list">
            <c:forEach items="${notices}" var="n">
                <a class="comment-notice${n.noticeUnread ? ' is-unread' : ''}" href="${ctx}/post/detail?id=${n.postId}">
                    <span class="comment-avatar"><c:out value="${fn:substring(n.actorName, 0, 1)}"/><c:if test="${n.noticeUnread}"><span class="comment-dot"></span></c:if></span>
                    <span class="comment-main">
                        <span class="comment-head">
                            <span class="comment-title"><c:out value="${noticeTitle}"/></span>
                            <span class="comment-date"><fmt:formatDate value="${n.createdAt}" pattern="yyyy/MM/dd"/></span>
                        </span>
                        <span class="comment-text"><c:out value="${n.actorName}"/> <c:out value="${noticeVerb}"/>：<c:out value="${n.postTitle}"/></span>
                    </span>
                </a>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<div class="msg-end">没有更多了</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
