package com.campusforum.servlet;

import com.campusforum.entity.Post;
import com.campusforum.entity.Reply;
import com.campusforum.entity.User;
import com.campusforum.service.AuthService;
import com.campusforum.service.PostInteractionService;
import com.campusforum.service.PostService;
import com.campusforum.service.ReplyService;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 我的页面：查看我的发帖、别人对我的回复，并可修改昵称。
 * 地址：GET /me（页面）、POST /me/nickname（改昵称）。
 */
public class MeServlet extends HttpServlet {

    private final PostService postService = new PostService();
    private final ReplyService replyService = new ReplyService();
    private final AuthService authService = new AuthService();
    private final PostInteractionService interactionService = new PostInteractionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null || action.isEmpty() || "/".equals(action)) {
            showMe(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if ("/nickname".equals(action)) {
            changeNickname(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showMe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("loginUser");
        List<Post> myPosts = postService.listByAuthor(user.getId());
        interactionService.fillStates(myPosts, user.getId());
        List<Reply> repliesToMe = replyService.listRepliesToMe(user.getId());
        request.setAttribute("myPosts", myPosts);
        request.setAttribute("repliesToMe", repliesToMe);
        request.setAttribute("pageTitle", "我的页面");
        request.getRequestDispatcher("/WEB-INF/views/me.jsp").forward(request, response);
    }

    private void changeNickname(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("loginUser");
        String nickname = WebUtil.param(request, "nickname");
        try {
            User updated = authService.updateNickname(user.getId(), nickname);
            request.getSession().setAttribute("loginUser", updated);
            request.getSession().setAttribute("flash", "昵称已修改");
            response.sendRedirect(request.getContextPath() + "/me");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("nicknameInput", nickname);
            showMe(request, response);
        }
    }
}
