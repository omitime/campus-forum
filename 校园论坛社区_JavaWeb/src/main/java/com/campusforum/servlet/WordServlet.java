package com.campusforum.servlet;

import com.campusforum.entity.User;
import com.campusforum.service.AccessDeniedException;
import com.campusforum.service.SensitiveWordService;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 管理员 · 敏感词词表管理（/admin/words）。
 */
public class WordServlet extends HttpServlet {

    private final SensitiveWordService wordService = new SensitiveWordService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showList(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        try {
            if ("/add".equals(action)) {
                wordService.add(WebUtil.param(request, "word"), loginUser);
                request.getSession().setAttribute("flash", "敏感词已添加");
                response.sendRedirect(request.getContextPath() + "/admin/words");
            } else if ("/delete".equals(action)) {
                wordService.delete(WebUtil.longParam(request, "id", -1), loginUser);
                request.getSession().setAttribute("flash", "敏感词已删除");
                response.sendRedirect(request.getContextPath() + "/admin/words");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (AccessDeniedException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("pageTitle", "无权限");
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showList(request, response);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("words", wordService.listAll());
        request.setAttribute("pageTitle", "敏感词管理");
        request.getRequestDispatcher("/WEB-INF/views/admin/words.jsp").forward(request, response);
    }
}
