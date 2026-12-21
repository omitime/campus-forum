package com.campusforum.servlet;

import com.campusforum.entity.Post;
import com.campusforum.entity.User;
import com.campusforum.service.AuthService;
import com.campusforum.service.BoardService;
import com.campusforum.service.PostInteractionService;
import com.campusforum.service.PostService;
import com.campusforum.service.ReplyService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 版块广场（首页）：版块列表 + 最新帖子 + 全站统计。
 */
public class HomeServlet extends HttpServlet {

    private final BoardService boardService = new BoardService();
    private final PostService postService = new PostService();
    private final ReplyService replyService = new ReplyService();
    private final AuthService authService = new AuthService();
    private final PostInteractionService interactionService = new PostInteractionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("boards", boardService.listWithPostCount());
        List<Post> latestPosts = postService.latest(6);
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        interactionService.fillStates(latestPosts, loginUser == null ? 0 : loginUser.getId());
        request.setAttribute("latestPosts", latestPosts);
        request.setAttribute("postCount", postService.countAll());
        request.setAttribute("replyCount", replyService.countAll());
        request.setAttribute("userCount", authService.countUsers());
        request.setAttribute("pageTitle", "首页");
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
