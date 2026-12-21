package com.campusforum.servlet;

import com.campusforum.entity.User;
import com.campusforum.service.AuthService;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录 / 注册 / 退出。
 */
public class AuthServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        if ("/login".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("loginUser") != null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }
            request.setAttribute("pageTitle", "登录");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        } else if ("/register".equals(action)) {
            request.setAttribute("pageTitle", "注册");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        } else if ("/logout".equals(action)) {
            logout(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if ("/login".equals(action)) {
            login(request, response);
        } else if ("/register".equals(action)) {
            register(request, response);
        } else if ("/logout".equals(action)) {
            logout(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebUtil.param(request, "username");
        String password = request.getParameter("password");
        if (password == null) {
            password = "";
        }
        User user = authService.login(username, password);
        if (user == null) {
            request.setAttribute("error", "用户名或密码错误");
            request.setAttribute("username", username);
            request.setAttribute("pageTitle", "登录");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        request.getSession(true).setAttribute("loginUser", user);

        String redirect = request.getParameter("redirect");
        String ctx = request.getContextPath();
        if (redirect != null && !redirect.isEmpty()
                && redirect.startsWith(ctx + "/") && !redirect.contains("://")) {
            response.sendRedirect(redirect);
            return;
        }
        response.sendRedirect(ctx + "/home");
    }

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = WebUtil.param(request, "username");
        String nickname = WebUtil.param(request, "nickname");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        try {
            authService.register(username, nickname, password, confirmPassword);
            request.getSession(true).setAttribute("flash", "注册成功，请登录");
            response.sendRedirect(request.getContextPath() + "/auth/login");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("username", username);
            request.setAttribute("nickname", nickname);
            request.setAttribute("pageTitle", "注册");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        }
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
