<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <a class="back-link" href="${ctx}/home">返回首页</a>
        <h1>全部帖子</h1>
        <p class="muted">共 ${pageResult.totalCount} 篇</p>
    </div>
</div>

<c:choose>
    <c:when test="${pageResult.totalCount == 0}">
        <div class="empty-state">还没有帖子，来发第一帖吧。</div>
    </c:when>
    <c:otherwise>
        <div class="post-list">
            <c:forEach items="${pageResult.data}" var="p">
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

        <c:if test="${pageResult.totalPages > 1}">
            <nav class="pagination">
                <c:choose>
                    <c:when test="${pageResult.hasPrev}">
                        <c:url var="prevUrl" value="/post/all">
                            <c:param name="page" value="${pageResult.pageNo - 1}"/>
                        </c:url>
                        <a class="page-link" href="${prevUrl}">上一页</a>
                    </c:when>
                    <c:otherwise><span class="page-link disabled">上一页</span></c:otherwise>
                </c:choose>

                <c:forEach begin="1" end="${pageResult.totalPages}" var="i">
                    <c:choose>
                        <c:when test="${i == pageResult.pageNo}">
                            <span class="page-link current">${i}</span>
                        </c:when>
                        <c:otherwise>
                            <c:url var="numUrl" value="/post/all">
                                <c:param name="page" value="${i}"/>
                            </c:url>
                            <a class="page-link" href="${numUrl}">${i}</a>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>

                <c:choose>
                    <c:when test="${pageResult.hasNext}">
                        <c:url var="nextUrl" value="/post/all">
                            <c:param name="page" value="${pageResult.pageNo + 1}"/>
                        </c:url>
                        <a class="page-link" href="${nextUrl}">下一页</a>
                    </c:when>
                    <c:otherwise><span class="page-link disabled">下一页</span></c:otherwise>
                </c:choose>
                <span class="page-info">第 ${pageResult.pageNo} / ${pageResult.totalPages} 页</span>
            </nav>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
