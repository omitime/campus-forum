package com.campusforum.servlet;

import com.campusforum.service.AuthService;
import com.campusforum.service.PostService;
import com.campusforum.service.ReplyService;
import com.campusforum.service.SensitiveWordService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 管理后台首页：统计数字 + 入口。仅管理员可进（由 LoginFilter 把关）。
 */
public class AdminServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final PostService postService = new PostService();
    private final ReplyService replyService = new ReplyService();
    private final SensitiveWordService wordService = new SensitiveWordService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("userCount", authService.countUsers());
        request.setAttribute("postCount", postService.countAll());
        request.setAttribute("replyCount", replyService.countAll());
        request.setAttribute("wordCount", wordService.count());
        request.setAttribute("latestPosts", postService.latest(8));
        request.setAttribute("pageTitle", "管理后台");
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }
}
