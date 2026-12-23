package com.campusforum.servlet;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.NoticeReadDao;
import com.campusforum.entity.Conversation;
import com.campusforum.entity.InteractionNotice;
import com.campusforum.entity.PrivateMessage;
import com.campusforum.entity.Reply;
import com.campusforum.entity.SystemNotice;
import com.campusforum.entity.User;
import com.campusforum.service.MessageService;
import com.campusforum.service.PostInteractionService;
import com.campusforum.service.ReplyService;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 消息通知：评论通知 + 点赞 + 插眼 + 系统通知 + 私信。
 *
 *   GET  /message                   消息通知主页（各分类入口 + 私信会话列表）
 *   GET  /message/comments          评论页（收到新评论列表）
 *   GET  /message/likes             点赞通知页
 *   GET  /message/watches           插眼通知页
 *   GET  /message/system            系统通知页（帖子被置顶 / 加精 / 删除）
 *   GET  /message/chat?peerId=      和某个同学的私信对话
 *   GET  /message/readAllComments   评论全部已读
 *   GET  /message/readAllLikes      点赞全部已读
 *   GET  /message/readAllWatches    插眼全部已读
 *   GET  /message/readAllSystem     系统通知全部已读
 *   GET  /message/readAllPrivate    私信全部已读
 *   POST /message/send              发私信
 *
 * 评论 / 点赞 / 插眼的已读状态存在数据库 t_notice_read 表里（按用户），跨登录有效。
 */
public class MessageServlet extends HttpServlet {

    private static final String TYPE_COMMENT = "comment";
    private static final String TYPE_LIKE = "like";
    private static final String TYPE_WATCH = "watch";

    private final MessageService messageService = new MessageService();
    private final ReplyService replyService = new ReplyService();
    private final PostInteractionService interactionService = new PostInteractionService();
    private final NoticeReadDao noticeReadDao = DaoFactory.noticeReadDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        String action = request.getPathInfo();
        if (action == null || action.isEmpty() || "/".equals(action)) {
            showCenter(request, response);
        } else if ("/comments".equals(action)) {
            showComments(request, response);
        } else if ("/likes".equals(action)) {
            showInteractions(request, response, true);
        } else if ("/watches".equals(action)) {
            showInteractions(request, response, false);
        } else if ("/system".equals(action)) {
            showSystemNotices(request, response);
        } else if ("/chat".equals(action)) {
            showChat(request, response);
        } else if ("/readAllComments".equals(action)) {
            markAllCommentsRead(request);
            response.sendRedirect(request.getContextPath() + "/message/comments");
        } else if ("/readAllPrivate".equals(action)) {
            User me = (User) request.getSession().getAttribute("loginUser");
            messageService.markAllRead(me.getId());
            response.sendRedirect(request.getContextPath() + "/message");
        } else if ("/readAllLikes".equals(action)) {
            markAllInteractionsRead(request, true);
            response.sendRedirect(request.getContextPath() + "/message/likes");
        } else if ("/readAllWatches".equals(action)) {
            markAllInteractionsRead(request, false);
            response.sendRedirect(request.getContextPath() + "/message/watches");
        } else if ("/readAllSystem".equals(action)) {
            User me = (User) request.getSession().getAttribute("loginUser");
            messageService.markAllSystemRead(me.getId());
            response.sendRedirect(request.getContextPath() + "/message/system");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if ("/send".equals(action)) {
            sendMessage(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** 消息通知主页：各分类未读 + 私信会话列表。 */
    private void showCenter(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<Conversation> conversations = messageService.listConversations(me.getId());
        request.setAttribute("conversations", conversations);
        request.setAttribute("unreadPrivate", messageService.countUnreadPrivate(me.getId()));
        Set<Long> commentRead = noticeReadDao.findReadIds(me.getId(), TYPE_COMMENT);
        request.setAttribute("commentUnread", messageService.countUnreadComments(me.getId(), commentRead));
        request.setAttribute("likeUnread", countUnread(interactionService.listLikeNotices(me.getId()), noticeReadDao.findReadIds(me.getId(), TYPE_LIKE)));
        request.setAttribute("watchUnread", countUnread(interactionService.listWatchNotices(me.getId()), noticeReadDao.findReadIds(me.getId(), TYPE_WATCH)));
        request.setAttribute("systemUnread", messageService.countUnreadSystem(me.getId()));
        request.setAttribute("pageTitle", "消息通知");
        request.getRequestDispatcher("/WEB-INF/views/message/index.jsp").forward(request, response);
    }

    /** 系统通知页：管理员置顶 / 加精 / 删除我的帖子；打开即全部已读。 */
    private void showSystemNotices(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<SystemNotice> notices = messageService.listSystemNotices(me.getId());
        messageService.markAllSystemRead(me.getId());
        request.setAttribute("notices", notices);
        request.setAttribute("systemUnread", 0);
        request.setAttribute("pageTitle", "系统通知");
        request.getRequestDispatcher("/WEB-INF/views/message/system.jsp").forward(request, response);
    }

    /** 评论页：别人对我的帖子的每条回复，都是一条“收到新评论”；打开即全部已读。 */
    private void showComments(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<Reply> comments = replyService.listRepliesToMe(me.getId());
        List<Long> ids = new ArrayList<Long>();
        for (Reply r : comments) {
            r.setNoticeUnread(false);
            ids.add(r.getId());
        }
        noticeReadDao.markAllRead(me.getId(), TYPE_COMMENT, ids);
        request.setAttribute("comments", comments);
        request.setAttribute("commentUnread", 0);
        request.setAttribute("pageTitle", "评论");
        request.getRequestDispatcher("/WEB-INF/views/message/comments.jsp").forward(request, response);
    }

    /** 和某个同学的私信对话。 */
    private void showChat(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        long peerId = WebUtil.longParam(request, "peerId", -1);
        List<PrivateMessage> messages = messageService.listConversation(me.getId(), peerId);
        if (messages.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "会话不存在");
            return;
        }
        messageService.markConversationRead(me.getId(), peerId);
        request.setAttribute("messages", messages);
        request.setAttribute("peerId", peerId);
        request.setAttribute("peerName", messageService.peerName(peerId));
        request.setAttribute("pageTitle", "私信 · " + messageService.peerName(peerId));
        request.getRequestDispatcher("/WEB-INF/views/message/chat.jsp").forward(request, response);
    }

    private void sendMessage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        long peerId = WebUtil.longParam(request, "peerId", -1);
        String content = WebUtil.param(request, "content");
        try {
            messageService.send(me.getId(), peerId, content);
            response.sendRedirect(request.getContextPath() + "/message/chat?peerId=" + peerId);
        } catch (IllegalArgumentException e) {
            List<PrivateMessage> messages = messageService.listConversation(me.getId(), peerId);
            request.setAttribute("messages", messages);
            request.setAttribute("peerId", peerId);
            request.setAttribute("peerName", messageService.peerName(peerId));
            request.setAttribute("error", e.getMessage());
            request.setAttribute("content", content);
            request.setAttribute("pageTitle", "私信 · " + messageService.peerName(peerId));
            request.getRequestDispatcher("/WEB-INF/views/message/chat.jsp").forward(request, response);
        }
    }

    private void markAllCommentsRead(HttpServletRequest request) {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<Reply> comments = replyService.listRepliesToMe(me.getId());
        List<Long> ids = new ArrayList<Long>();
        for (Reply r : comments) {
            ids.add(r.getId());
        }
        noticeReadDao.markAllRead(me.getId(), TYPE_COMMENT, ids);
    }

    /** 点赞 / 插眼 通知页；打开即全部已读。 */
    private void showInteractions(HttpServletRequest request, HttpServletResponse response, boolean like)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<InteractionNotice> notices = like
                ? interactionService.listLikeNotices(me.getId())
                : interactionService.listWatchNotices(me.getId());
        List<Long> ids = new ArrayList<Long>();
        for (InteractionNotice n : notices) {
            n.setNoticeUnread(false);
            ids.add(n.getId());
        }
        noticeReadDao.markAllRead(me.getId(), like ? TYPE_LIKE : TYPE_WATCH, ids);
        request.setAttribute("notices", notices);
        request.setAttribute("noticeUnread", 0);
        request.setAttribute("noticeName", like ? "点赞" : "插眼");
        request.setAttribute("noticeTitle", like ? "收到新点赞" : "收到新插眼");
        request.setAttribute("noticeVerb", like ? "赞了你的帖子" : "插眼了你的帖子");
        request.setAttribute("readAllUrl", like ? "/message/readAllLikes" : "/message/readAllWatches");
        request.setAttribute("pageTitle", like ? "点赞" : "插眼");
        request.getRequestDispatcher("/WEB-INF/views/message/interactions.jsp").forward(request, response);
    }

    private void markAllInteractionsRead(HttpServletRequest request, boolean like) {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<InteractionNotice> notices = like
                ? interactionService.listLikeNotices(me.getId())
                : interactionService.listWatchNotices(me.getId());
        List<Long> ids = new ArrayList<Long>();
        for (InteractionNotice n : notices) {
            ids.add(n.getId());
        }
        noticeReadDao.markAllRead(me.getId(), like ? TYPE_LIKE : TYPE_WATCH, ids);
    }

    private int countUnread(List<InteractionNotice> notices, Set<Long> read) {
        int n = 0;
        for (InteractionNotice notice : notices) {
            if (!read.contains(notice.getId())) {
                n++;
            }
        }
        return n;
    }
}
