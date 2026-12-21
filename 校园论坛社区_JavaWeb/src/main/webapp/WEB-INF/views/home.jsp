<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="search-row">
    <form class="search-form" action="${ctx}/post/search" method="get">
        <input type="text" name="keyword" placeholder="搜索帖子标题或内容…"
               value="<c:out value='${param.keyword}'/>">
        <button class="btn btn-primary" type="submit">搜索</button>
    </form>
</div>

<section class="section">
    <div class="section-head">
        <h2>浏览版块</h2>
    </div>
    <div class="board-grid">
        <c:forEach items="${boards}" var="b">
            <a class="board-card" href="${ctx}/post/list?boardId=${b.id}">
                <h3><c:out value="${b.name}"/></h3>
                <p><c:out value="${b.description}"/></p>
                <span class="board-count">${b.postCount} 篇帖子</span>
            </a>
        </c:forEach>
    </div>
</section>

<section class="section">
    <div class="section-head">
        <h2>最新帖子</h2>
        <a class="link-more" href="${ctx}/post/all">查看全部</a>
    </div>
    <div class="latest-list">
        <c:forEach items="${latestPosts}" var="p">
            <div class="latest-row">
                <div class="latest-main">
                    <a class="latest-title" href="${ctx}/post/detail?id=${p.id}"><c:out value="${p.title}"/></a>
                    <p class="latest-excerpt"><c:out value="${p.excerpt}"/></p>
                </div>
                <span class="muted">
                    <c:out value="${p.boardName}"/> ·
                    <c:out value="${p.authorName}"/>（@<c:out value="${p.authorUsername}"/>） ·
                    <fmt:formatDate value="${p.createdAt}" pattern="MM-dd HH:mm"/> ·
                    回复 ${p.replyCount} · 点赞 ${p.likeCount}
                </span>
            </div>
        </c:forEach>
    </div>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
