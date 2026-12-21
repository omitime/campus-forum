<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <h1>我的页面</h1>
    </div>
</div>

<section class="card profile-card">
    <div class="profile-top">
        <span class="avatar-dot avatar-lg"><c:out value="${fn:substring(sessionScope.loginUser.nickname, 0, 1)}"/></span>
        <div>
            <div class="profile-nickname"><c:out value="${sessionScope.loginUser.nickname}"/></div>
            <div class="muted">用户名：<c:out value="${sessionScope.loginUser.username}"/> · 注册时间 <fmt:formatDate value="${sessionScope.loginUser.createdAt}" pattern="yyyy-MM-dd HH:mm"/></div>
        </div>
    </div>

    <c:set var="nickValue" value="${empty nicknameInput ? sessionScope.loginUser.nickname : nicknameInput}"/>
    <form class="nickname-form" method="post" action="${ctx}/me/nickname">
        <label for="nickname">修改昵称</label>
        <input class="input" type="text" id="nickname" name="nickname" maxlength="20" required
               value="<c:out value='${nickValue}'/>">
        <button class="btn btn-primary" type="submit">保存</button>
    </form>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>
</section>

<section class="section">
    <div class="section-head">
        <h2>我的发帖</h2>
        <span class="muted">共 ${fn:length(myPosts)} 篇</span>
    </div>
    <c:choose>
        <c:when test="${empty myPosts}">
            <div class="empty-state">你还没有发过帖子。<a href="${ctx}/post/new">去发帖</a></div>
        </c:when>
        <c:otherwise>
            <div class="post-list">
                <c:forEach items="${myPosts}" var="p">
                    <article class="post-item${p.pinned ? ' is-pinned' : ''}">
                        <div class="post-item-head">
                            <c:if test="${p.pinned}"><span class="badge badge-pin">置顶</span></c:if>
                            <c:if test="${p.featured}"><span class="badge badge-feature">精华</span></c:if>
                            <span class="badge badge-board"><c:out value="${p.boardName}"/></span>
                            <a class="post-title" href="${ctx}/post/detail?id=${p.id}"><c:out value="${p.title}"/></a>
                        </div>
                        <p class="post-excerpt"><c:out value="${p.excerpt}"/></p>
                        <div class="post-meta">
                            <span><c:out value="${p.authorName}"/>（@<c:out value="${p.authorUsername}"/>）</span>
                            <span><fmt:formatDate value="${p.createdAt}" pattern="yyyy-MM-dd HH:mm"/></span>
                            <span class="meta-right">回复 ${p.replyCount} · 浏览 ${p.viewCount} · 点赞 ${p.likeCount}</span>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="section">
    <div class="section-head">
        <h2>别人对我的回复</h2>
        <span class="muted">共 ${fn:length(repliesToMe)} 条</span>
    </div>
    <c:choose>
        <c:when test="${empty repliesToMe}">
            <div class="empty-state">还没有别人回复你的帖子。</div>
        </c:when>
        <c:otherwise>
            <div class="reply-notice-list">
                <c:forEach items="${repliesToMe}" var="r">
                    <div class="reply-notice">
                        <div class="reply-notice-head">
                            <span class="reply-author"><c:out value="${r.authorName}"/>（@<c:out value="${r.authorUsername}"/>）</span>
                            <span class="muted">回复了你的帖子</span>
                            <a href="${ctx}/post/detail?id=${r.postId}#replies"><c:out value="${r.postTitle}"/></a>
                            <span class="muted reply-notice-time"><fmt:formatDate value="${r.createdAt}" pattern="yyyy-MM-dd HH:mm"/></span>
                        </div>
                        <p class="reply-notice-content"><c:out value="${r.content}"/></p>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
