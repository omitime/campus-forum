<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="msg-pagehead">
    <a class="back-link" href="${ctx}/message">返回消息通知</a>
    <div class="msg-pagehead-row">
        <h1>系统通知</h1>
        <c:if test="${systemUnread > 0}">
            <a class="msg-readall" href="${ctx}/message/readAllSystem">全部已读</a>
        </c:if>
    </div>
</div>

<c:choose>
    <c:when test="${empty notices}">
        <div class="empty-state">还没有系统通知。管理员置顶、加精或删除你的帖子后，会在这里通知你。</div>
    </c:when>
    <c:otherwise>
        <div class="comment-notice-list">
            <c:forEach items="${notices}" var="n">
                <div class="comment-notice${not n.read ? ' is-unread' : ''}">
                    <span class="comment-avatar msg-cat-sys"><c:out value="${fn:substring(n.typeLabel, 0, 1)}"/><c:if test="${not n.read}"><span class="comment-dot"></span></c:if></span>
                    <span class="comment-main">
                        <span class="comment-head">
                            <span class="comment-title"><c:out value="${n.typeLabel}"/></span>
                            <span class="comment-date"><fmt:formatDate value="${n.createdAt}" pattern="yyyy/MM/dd HH:mm"/></span>
                        </span>
                        <span class="comment-text"><c:out value="${n.content}"/></span>
                        <span class="comment-post">《<c:out value="${n.postTitle}"/>》</span>
                    </span>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<div class="msg-end">没有更多了</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
