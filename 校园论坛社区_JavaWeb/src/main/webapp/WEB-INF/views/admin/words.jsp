<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="page-head">
    <div>
        <a class="back-link" href="${ctx}/admin">← 返回管理后台</a>
        <h1>敏感词管理</h1>
        <p class="muted">共 ${fn:length(words)} 条。发帖 / 回帖命中敏感词时，会自动替换为等长 “*”。</p>
    </div>
</div>

<c:if test="${not empty error}">
    <div class="alert alert-error"><c:out value="${error}"/></div>
</c:if>

<div class="card add-word-card">
    <form class="inline-add" method="post" action="${ctx}/admin/words/add">
        <label class="sr-only" for="word">敏感词</label>
        <input id="word" class="input" type="text" name="word" maxlength="20"
               placeholder="输入要屏蔽的词（最多 20 个字）" required>
        <button class="btn btn-primary" type="submit">添加敏感词</button>
    </form>
</div>

<div class="data-table-wrap">
    <table class="data-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>敏感词</th>
            <th>添加时间</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach items="${words}" var="w">
            <tr>
                <td>${w.id}</td>
                <td><code class="word-tag"><c:out value="${w.word}"/></code></td>
                <td><fmt:formatDate value="${w.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                    <form class="inline-form" method="post" action="${ctx}/admin/words/delete"
                          onsubmit="return confirm('确定删除该敏感词吗？');">
                        <input type="hidden" name="id" value="${w.id}">
                        <button class="link-btn danger" type="submit">删除</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<div class="hint-box">
    匹配前会做归一化（去空白 / 零宽、全角转半角、转小写），像 “代 考” “ＤＡＩ考” 这样的绕过写法也能命中。
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
