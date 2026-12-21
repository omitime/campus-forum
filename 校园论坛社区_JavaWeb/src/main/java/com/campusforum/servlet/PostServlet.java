package com.campusforum.servlet;

import com.campusforum.entity.Board;
import com.campusforum.entity.Post;
import com.campusforum.entity.Reply;
import com.campusforum.entity.User;
import com.campusforum.service.AccessDeniedException;
import com.campusforum.service.BoardService;
import com.campusforum.service.PostInteractionService;
import com.campusforum.service.PostService;
import com.campusforum.service.ReplyService;
import com.campusforum.util.PageResult;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 帖子控制器：列表 / 详情 / 搜索 / 发帖 / 删帖 / 置顶 / 加精。
 * 地址形如 /post/list?boardId=1&page=2，由 web.xml 的 /post/* 映射进来。
 */
public class PostServlet extends HttpServlet {

    private final PostService postService = new PostService();
    private final BoardService boardService = new BoardService();
    private final ReplyService replyService = new ReplyService();
    private final PostInteractionService interactionService = new PostInteractionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "/list";
        }
        if ("/list".equals(action)) {
            showList(request, response);
        } else if ("/detail".equals(action)) {
            showDetail(request, response);
        } else if ("/all".equals(action)) {
            showAll(request, response);
        } else if ("/search".equals(action)) {
            showSearch(request, response);
        } else if ("/new".equals(action)) {
            showNew(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if ("/create".equals(action)) {
            handleCreate(request, response);
        } else if ("/delete".equals(action)) {
            handleDelete(request, response);
        } else if ("/pin".equals(action)) {
            handlePin(request, response);
        } else if ("/feature".equals(action)) {
            handleFeature(request, response);
        } else if ("/like".equals(action)) {
            handleLike(request, response);
        } else if ("/watch".equals(action)) {
            handleWatch(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ------------------------------------------------------------------
    // 查询
    // ------------------------------------------------------------------

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long boardId = WebUtil.longParam(request, "boardId", -1);
        Board board = boardService.getById(boardId);
        if (board == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "版块不存在");
            return;
        }
        int pageNo = WebUtil.intParam(request, "page", 1);
        PageResult<Post> pageResult = postService.pageByBoard(boardId, pageNo);
        interactionService.fillStates(pageResult.getData(), viewerId(request));

        request.setAttribute("board", board);
        request.setAttribute("pageResult", pageResult);
        request.setAttribute("pageTitle", board.getName());
        request.getRequestDispatcher("/WEB-INF/views/post/list.jsp").forward(request, response);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = WebUtil.longParam(request, "id", -1);
        Post post = postService.detail(id);
        if (post == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "帖子不存在或已删除");
            return;
        }
        List<Reply> replies = replyService.listByPost(id);
        interactionService.fillState(post, viewerId(request));

        request.setAttribute("post", post);
        request.setAttribute("board", boardService.getById(post.getBoardId()));
        request.setAttribute("replies", replies);
        request.setAttribute("pageTitle", post.getTitle());
        request.getRequestDispatcher("/WEB-INF/views/post/detail.jsp").forward(request, response);
    }

    private void showAll(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int pageNo = WebUtil.intParam(request, "page", 1);
        PageResult<Post> pageResult = postService.all(pageNo);
        interactionService.fillStates(pageResult.getData(), viewerId(request));

        request.setAttribute("pageResult", pageResult);
        request.setAttribute("pageTitle", "全部帖子");
        request.getRequestDispatcher("/WEB-INF/views/post/all.jsp").forward(request, response);
    }

    private void showSearch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = WebUtil.param(request, "keyword");
        int pageNo = WebUtil.intParam(request, "page", 1);
        PageResult<Post> pageResult = postService.search(keyword, pageNo);
        interactionService.fillStates(pageResult.getData(), viewerId(request));

        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageResult", pageResult);
        request.setAttribute("pageTitle", "搜索帖子");
        request.getRequestDispatcher("/WEB-INF/views/post/list.jsp").forward(request, response);
    }

    private void showNew(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("boards", boardService.listWithPostCount());
        request.setAttribute("selectedBoardId", WebUtil.longParam(request, "boardId", 0));
        request.setAttribute("pageTitle", "发布新帖");
        request.getRequestDispatcher("/WEB-INF/views/post/new.jsp").forward(request, response);
    }

    // ------------------------------------------------------------------
    // 写操作
    // ------------------------------------------------------------------

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        long boardId = WebUtil.longParam(request, "boardId", -1);
        String title = WebUtil.param(request, "title");
        String content = WebUtil.param(request, "content");

        try {
            PostService.CreateResult result = postService.create(loginUser, boardId, title, content);
            String message = "发帖成功";
            if (!result.getHitWords().isEmpty()) {
                message += "（已自动过滤敏感词：" + String.join("、", result.getHitWords()) + "）";
            }
            request.getSession().setAttribute("flash", message);
            response.sendRedirect(request.getContextPath() + "/post/detail?id=" + result.getPost().getId());
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("boards", boardService.listWithPostCount());
            request.setAttribute("selectedBoardId", boardId);
            request.setAttribute("title", title);
            request.setAttribute("content", content);
            request.setAttribute("pageTitle", "发布新帖");
            request.getRequestDispatcher("/WEB-INF/views/post/new.jsp").forward(request, response);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = WebUtil.longParam(request, "id", -1);
        long boardId = WebUtil.longParam(request, "boardId", 0);
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        try {
            postService.delete(id, loginUser, loginUser.isAdmin() ? "违规帖子" : "作者删除");
            request.getSession().setAttribute("flash", loginUser.isAdmin() ? "已删除该帖子" : "已删除你的帖子");
            response.sendRedirect(request.getContextPath()
                    + (boardId > 0 ? "/post/list?boardId=" + boardId : "/home"));
        } catch (AccessDeniedException e) {
            send403(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void handlePin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = WebUtil.longParam(request, "id", -1);
        boolean pinned = "true".equals(request.getParameter("pinned"));
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        try {
            postService.setPinned(id, pinned, loginUser);
            request.getSession().setAttribute("flash", pinned ? "已置顶该帖子" : "已取消置顶");
            response.sendRedirect(request.getContextPath() + "/post/detail?id=" + id);
        } catch (AccessDeniedException e) {
            send403(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void handleFeature(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = WebUtil.longParam(request, "id", -1);
        boolean featured = "true".equals(request.getParameter("featured"));
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        try {
            postService.setFeatured(id, featured, loginUser);
            request.getSession().setAttribute("flash", featured ? "已将该帖设为精华" : "已取消精华");
            response.sendRedirect(request.getContextPath() + "/post/detail?id=" + id);
        } catch (AccessDeniedException e) {
            send403(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void send403(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("pageTitle", "无权限");
        request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
    }

    // ------------------------------------------------------------------
    // 点赞 / 插眼
    // ------------------------------------------------------------------

    private void handleLike(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        long id = WebUtil.longParam(request, "id", -1);
        try {
            boolean liked = interactionService.toggleLike(id, loginUser.getId());
            request.getSession().setAttribute("flash", liked ? "已点赞" : "已取消点赞");
            response.sendRedirect(request.getContextPath() + "/post/detail?id=" + id);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void handleWatch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        long id = WebUtil.longParam(request, "id", -1);
        try {
            boolean watched = interactionService.toggleWatch(id, loginUser.getId());
            request.getSession().setAttribute("flash", watched ? "已插眼" : "已取消插眼");
            response.sendRedirect(request.getContextPath() + "/post/detail?id=" + id);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private long viewerId(HttpServletRequest request) {
        User u = (User) request.getSession().getAttribute("loginUser");
        return u == null ? 0 : u.getId();
    }
}
