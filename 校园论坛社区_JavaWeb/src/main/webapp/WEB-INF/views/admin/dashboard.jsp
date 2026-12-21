<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <p class="hero-kicker">ADMIN CONSOLE</p>
        <h1>管理后台</h1>
        <p class="muted">管理员可置顶、加精、删除违规帖子，并维护敏感词词表。</p>
    </div>
    <a class="btn btn-primary" href="${ctx}/admin/words">敏感词管理 →</a>
</div>

<div class="stat-grid">
    <div class="stat-card"><strong>${userCount}</strong><span>注册用户</span></div>
    <div class="stat-card"><strong>${postCount}</strong><span>帖子</span></div>
    <div class="stat-card"><strong>${replyCount}</strong><span>回复</span></div>
    <div class="stat-card"><strong>${wordCount}</strong><span>敏感词</span></div>
</div>

<div class="hint-box">
    管理操作入口在帖子详情页：<strong>置顶</strong>（置顶的帖子排在同版块最前）、
    <strong>设为精华</strong>（显示“精华”徽章）、<strong>删除帖子</strong>（管理违规帖，删除后不可见）。
</div>

<section class="section">
    <div class="section-head">
        <h2>最新帖子</h2>
        <span class="muted">点击标题进入详情页执行管理操作</span>
    </div>
    <div class="data-table-wrap">
        <table class="data-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>标题</th>
                <th>版块</th>
                <th>作者</th>
                <th>回复</th>
                <th>状态</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${latestPosts}" var="p">
                <tr>
                    <td>${p.id}</td>
                    <td><a href="${ctx}/post/detail?id=${p.id}"><c:out value="${p.title}"/></a></td>
                    <td><c:out value="${p.boardName}"/></td>
                    <td><c:out value="${p.authorName}"/></td>
                    <td>${p.replyCount}</td>
                    <td>
                        <c:if test="${p.pinned}"><span class="badge badge-pin">置顶</span></c:if>
                        <c:if test="${p.featured}"><span class="badge badge-feature">精华</span></c:if>
                        <c:if test="${not p.pinned and not p.featured}"><span class="muted">—</span></c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
