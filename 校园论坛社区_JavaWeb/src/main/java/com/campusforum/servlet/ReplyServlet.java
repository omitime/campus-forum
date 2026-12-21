package com.campusforum.servlet;

import com.campusforum.entity.Reply;
import com.campusforum.entity.User;
import com.campusforum.service.AccessDeniedException;
import com.campusforum.service.ReplyService;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 回复控制器：发表回复 / 删除回复。
 */
public class ReplyServlet extends HttpServlet {

    private final ReplyService replyService = new ReplyService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if ("/create".equals(action)) {
            handleCreate(request, response);
        } else if ("/delete".equals(action)) {
            handleDelete(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        long postId = WebUtil.longParam(request, "postId", -1);
        String content = WebUtil.param(request, "content");
        try {
            Reply reply = replyService.create(loginUser, postId, content);
            String message = "回复成功";
            if (!reply.getContent().equals(content)) {
                message += "（已自动过滤敏感词）";
            }
            request.getSession().setAttribute("flash", message);
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("flash", "回复失败：" + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/post/detail?id=" + postId + "#replies");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = WebUtil.longParam(request, "id", -1);
        long postId = WebUtil.longParam(request, "postId", -1);
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        try {
            replyService.delete(id, loginUser);
            request.getSession().setAttribute("flash", "回复已删除");
        } catch (AccessDeniedException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("pageTitle", "无权限");
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("flash", "删除失败：" + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/post/detail?id=" + postId + "#replies");
    }
}
