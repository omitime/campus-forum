<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="msg-pagehead">
    <a class="back-link" href="${ctx}/message">返回消息通知</a>
    <div class="msg-pagehead-row">
        <h1>评论</h1>
        <c:if test="${commentUnread > 0}">
            <a class="msg-readall" href="${ctx}/message/readAllComments">全部已读</a>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${empty comments}">
        <div class="empty-state">还没有收到评论。</div>
    </c:when>
    <c:otherwise>
        <div class="comment-notice-list">
            <c:forEach items="${comments}" var="r">
                <a class="comment-notice${r.noticeUnread ? ' is-unread' : ''}" href="${ctx}/post/detail?id=${r.postId}#replies">
                    <span class="comment-avatar"><c:out value="${fn:substring(r.authorName, 0, 1)}"/><c:if test="${r.noticeUnread}"><span class="comment-dot"></span></c:if></span>
                    <span class="comment-main">
                        <span class="comment-head">
                            <span class="comment-title">收到新评论</span>
                            <span class="comment-date"><fmt:formatDate value="${r.createdAt}" pattern="yyyy/MM/dd"/></span>
                        </span>
                        <span class="comment-text"><c:out value="${r.authorName}"/> 评论了你的帖子：<c:out value="${r.content}"/></span>
                        <span class="comment-post">《<c:out value="${r.postTitle}"/>》</span>
                    </span>
                </a>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<div class="msg-end">没有更多了</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
