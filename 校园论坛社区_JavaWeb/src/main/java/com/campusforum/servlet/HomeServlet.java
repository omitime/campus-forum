package com.campusforum.servlet;

import com.campusforum.service.AuthService;
import com.campusforum.service.BoardService;
import com.campusforum.service.PostService;
import com.campusforum.service.ReplyService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 版块广场（首页）：版块列表 + 最新帖子 + 全站统计。
 */
public class HomeServlet extends HttpServlet {

    private final BoardService boardService = new BoardService();
    private final PostService postService = new PostService();
    private final ReplyService replyService = new ReplyService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("boards", boardService.listWithPostCount());
        request.setAttribute("latestPosts", postService.latest(6));
        request.setAttribute("postCount", postService.countAll());
        request.setAttribute("replyCount", replyService.countAll());
        request.setAttribute("userCount", authService.countUsers());
        request.setAttribute("pageTitle", "版块广场");
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
