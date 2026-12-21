<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<a class="back-link" href="${ctx}/post/list?boardId=${post.boardId}">返回 <c:out value="${board.name}"/></a>

<article class="card post-detail">
    <div class="detail-head">
        <div class="badges">
            <c:if test="${post.pinned}"><span class="badge badge-pin">置顶</span></c:if>
            <c:if test="${post.featured}"><span class="badge badge-feature">精华</span></c:if>
            <span class="badge badge-board"><c:out value="${board.name}"/></span>
        </div>
        <h1><c:out value="${post.title}"/></h1>
        <div class="post-meta">
            <span>作者：<c:out value="${post.authorName}"/>（@<c:out value="${post.authorUsername}"/>）</span>
            <span><fmt:formatDate value="${post.createdAt}" pattern="yyyy-MM-dd HH:mm"/></span>
            <span>浏览 ${post.viewCount}</span>
            <span>回复 ${post.replyCount}</span>
            <span>点赞 ${post.likeCount}</span>
            <span>插眼 ${post.watchCount}</span>
        </div>
    </div>

    <div class="post-content"><c:out value="${post.content}"/></div>

    <div class="detail-actions">
        <c:if test="${not empty sessionScope.loginUser}">
            <form class="inline-form" method="post" action="${ctx}/post/like">
                <input type="hidden" name="id" value="${post.id}">
                <button class="btn btn-sm ${post.liked ? 'btn-primary' : 'btn-ghost'}" type="submit">${post.liked ? '已点赞' : '点赞'} ${post.likeCount}</button>
            </form>
            <form class="inline-form" method="post" action="${ctx}/post/watch">
                <input type="hidden" name="id" value="${post.id}">
                <button class="btn btn-sm ${post.watched ? 'btn-primary' : 'btn-ghost'}" type="submit">${post.watched ? '已插眼' : '插眼'} ${post.watchCount}</button>
            </form>
            <c:if test="${sessionScope.loginUser.admin or sessionScope.loginUser.id == post.authorId}">
                <form class="inline-form" method="post" action="${ctx}/post/delete"
                      onsubmit="return confirm('确定删除该帖子吗？');">
                    <input type="hidden" name="id" value="${post.id}">
                    <input type="hidden" name="boardId" value="${post.boardId}">
                    <button class="btn btn-sm btn-danger" type="submit">删除帖子</button>
                </form>
            </c:if>
            <c:if test="${sessionScope.loginUser.admin}">
                <form class="inline-form" method="post" action="${ctx}/post/pin">
                    <input type="hidden" name="id" value="${post.id}">
                    <input type="hidden" name="pinned" value="${not post.pinned}">
                    <button class="btn btn-sm btn-ghost" type="submit">${post.pinned ? '取消置顶' : '置顶'}</button>
                </form>
                <form class="inline-form" method="post" action="${ctx}/post/feature">
                    <input type="hidden" name="id" value="${post.id}">
                    <input type="hidden" name="featured" value="${not post.featured}">
                    <button class="btn btn-sm btn-ghost" type="submit">${post.featured ? '取消精华' : '设为精华'}</button>
                </form>
            </c:if>
        </c:if>
    </div>
</article>

<section class="card replies" id="replies">
    <div class="replies-head">
        <h2>回复 <span class="count">${post.replyCount}</span></h2>
    </div>

    <c:choose>
        <c:when test="${empty replies}">
            <div class="empty-state small">还没有回复，来说两句吧。</div>
        </c:when>
        <c:otherwise>
            <div class="reply-list">
                <c:forEach items="${replies}" var="r">
                    <div class="reply-item">
                        <div class="reply-head">
                            <span class="reply-floor">#${r.floor}</span>
                            <span class="reply-author"><c:out value="${r.authorName}"/>（@<c:out value="${r.authorUsername}"/>）</span>
                            <span class="muted"><fmt:formatDate value="${r.createdAt}" pattern="yyyy-MM-dd HH:mm"/></span>
                            <c:if test="${not empty sessionScope.loginUser}">
                                <c:if test="${sessionScope.loginUser.admin or sessionScope.loginUser.id == r.authorId}">
                                    <form class="inline-form reply-delete" method="post" action="${ctx}/reply/delete"
                                          onsubmit="return confirm('确定删除这条回复吗？');">
                                        <input type="hidden" name="id" value="${r.id}">
                                        <input type="hidden" name="postId" value="${post.id}">
                                        <button class="link-btn danger" type="submit">删除</button>
                                    </form>
                                </c:if>
                            </c:if>
                        </div>
                        <div class="reply-content"><c:out value="${r.content}"/></div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <c:choose>
        <c:when test="${not empty sessionScope.loginUser}">
            <form class="reply-form" method="post" action="${ctx}/reply/create">
                <input type="hidden" name="postId" value="${post.id}">
                <label class="sr-only" for="reply-content">回复内容</label>
                <textarea id="reply-content" name="content" class="textarea" rows="4" maxlength="1000"
                          placeholder="写下你的回复…" required></textarea>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">发表回复</button>
                </div>
            </form>
        </c:when>
        <c:otherwise>
            <div class="login-hint"><a href="${ctx}/auth/login">登录</a> 后即可回帖。</div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
