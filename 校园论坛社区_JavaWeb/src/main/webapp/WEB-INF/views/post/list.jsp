<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:choose>
    <c:when test="${not empty board}">
        <div class="page-head">
            <div>
                <a class="back-link" href="${ctx}/home">返回首页</a>
                <h1><c:out value="${board.name}"/></h1>
                <p class="muted"><c:out value="${board.description}"/> · 共 ${pageResult.totalCount} 篇帖子</p>
            </div>
            <a class="btn btn-primary" href="${ctx}/post/new?boardId=${board.id}">＋ 发帖</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="page-head">
            <div>
                <a class="back-link" href="${ctx}/home">返回首页</a>
                <h1>搜索帖子</h1>
                <p class="muted">
                    <c:choose>
                        <c:when test="${not empty searchKeyword}">关键词：<strong><c:out value="${searchKeyword}"/></strong>，共 ${pageResult.totalCount} 条结果</c:when>
                        <c:otherwise></c:otherwise>
                    </c:choose>
                </p>
            </div>
            <form class="search-form" action="${ctx}/post/search" method="get">
                <input type="text" name="keyword" placeholder="搜索帖子标题或内容…"
                       value="<c:out value='${searchKeyword}'/>">
                <button class="btn btn-primary" type="submit">搜索</button>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<c:choose>
    <c:when test="${pageResult.totalCount == 0}">
        <div class="empty-state">
            <c:choose>
                <c:when test="${not empty searchKeyword}">没有找到相关帖子，换个关键词试试。</c:when>
                <c:otherwise>这个版块还没有帖子，来发第一帖吧。</c:otherwise>
            </c:choose>
        </div>
    </c:when>
    <c:otherwise>
        <div class="post-list">
            <c:forEach items="${pageResult.data}" var="p">
                <article class="post-item${p.pinned ? ' is-pinned' : ''}">
                    <div class="post-item-head">
                        <c:if test="${p.pinned}"><span class="badge badge-pin">置顶</span></c:if>
                        <c:if test="${p.featured}"><span class="badge badge-feature">精华</span></c:if>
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
            <c:set var="pageEndpoint" value="${empty searchKeyword ? '/post/list' : '/post/search'}"/>
            <nav class="pagination">
                <c:choose>
                    <c:when test="${pageResult.hasPrev}">
                        <c:url var="prevUrl" value="${pageEndpoint}">
                            <c:if test="${not empty board}"><c:param name="boardId" value="${board.id}"/></c:if>
                            <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}"/></c:if>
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
                            <c:url var="numUrl" value="${pageEndpoint}">
                                <c:if test="${not empty board}"><c:param name="boardId" value="${board.id}"/></c:if>
                                <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}"/></c:if>
                                <c:param name="page" value="${i}"/>
                            </c:url>
                            <a class="page-link" href="${numUrl}">${i}</a>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>

                <c:choose>
                    <c:when test="${pageResult.hasNext}">
                        <c:url var="nextUrl" value="${pageEndpoint}">
                            <c:if test="${not empty board}"><c:param name="boardId" value="${board.id}"/></c:if>
                            <c:if test="${not empty searchKeyword}"><c:param name="keyword" value="${searchKeyword}"/></c:if>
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
