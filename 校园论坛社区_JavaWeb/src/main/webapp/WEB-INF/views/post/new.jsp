<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="form-card">
    <a class="back-link" href="${ctx}/home">← 返回版块广场</a>
    <h1>发布新帖</h1>
    <p class="muted">请选择版块并填写标题和内容。内容命中敏感词会自动替换为等长 “*”。</p>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form method="post" action="${ctx}/post/create">
        <div class="form-group">
            <label for="boardId">所属版块</label>
            <select id="boardId" name="boardId" class="input" required>
                <option value="">请选择版块</option>
                <c:forEach items="${boards}" var="b">
                    <option value="${b.id}" ${b.id == selectedBoardId ? 'selected' : ''}><c:out value="${b.name}"/></option>
                </c:forEach>
            </select>
        </div>

        <div class="form-group">
            <label for="title">帖子标题</label>
            <input id="title" class="input" type="text" name="title" maxlength="80"
                   placeholder="用一句话概括你要说的事" required
                   value="${fn:escapeXml(empty title ? '' : title)}">
        </div>

        <div class="form-group">
            <label for="content">帖子内容</label>
            <textarea id="content" class="textarea" name="content" rows="10" maxlength="5000"
                      placeholder="写下帖子的详细内容…" required><c:out value="${content}"/></textarea>
        </div>

        <div class="form-actions">
            <a class="btn btn-ghost" href="${ctx}/home">取消</a>
            <button class="btn btn-primary" type="submit">发布帖子</button>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
