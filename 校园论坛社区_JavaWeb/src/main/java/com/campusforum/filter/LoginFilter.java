package com.campusforum.filter;

import com.campusforum.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 登录拦截过滤器。
 *
 * 规则：
 *   1. 公开页面（版块广场、帖子列表、帖子详情、搜索、登录注册、静态资源）直接放行；
 *   2. 其他地址必须先登录（Session 里没有 loginUser → 302 到登录页，带上 redirect）；
 *   3. 管理操作（/admin/**、/post/pin、/post/feature）还要求管理员身份，否则 403。
 */
public class LoginFilter implements Filter {

    public static final String SESSION_USER = "loginUser";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI();
        String ctx = req.getContextPath();
        if (ctx != null && !ctx.isEmpty() && path.startsWith(ctx)) {
            path = path.substring(ctx.length());
        }
        if (path.isEmpty()) {
            path = "/";
        }

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SESSION_USER);
        if (user == null) {
            String target = req.getRequestURI();
            String query = req.getQueryString();
            if (query != null && !query.isEmpty()) {
                target = target + "?" + query;
            }
            resp.sendRedirect(ctx + "/auth/login?redirect=" + URLEncoder.encode(target, "UTF-8"));
            return;
        }

        if (isAdminOnly(path) && !user.isAdmin()) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("pageTitle", "无权限");
            req.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(req, resp);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private boolean isPublic(String path) {
        if ("/".equals(path) || "/index.jsp".equals(path) || "/home".equals(path) || "/favicon.ico".equals(path)) {
            return true;
        }
        if (path.startsWith("/auth/") || path.startsWith("/static/")) {
            return true;
        }
        return "/post/list".equals(path) || "/post/detail".equals(path)
                || "/post/search".equals(path) || "/post/all".equals(path);
    }

    private boolean isAdminOnly(String path) {
        return path.startsWith("/admin")
                || "/post/pin".equals(path)
                || "/post/feature".equals(path);
    }
}
