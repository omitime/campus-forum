package com.campusforum.servlet;

import com.campusforum.entity.Conversation;
import com.campusforum.entity.InteractionNotice;
import com.campusforum.entity.PrivateMessage;
import com.campusforum.entity.Reply;
import com.campusforum.entity.User;
import com.campusforum.service.MessageService;
import com.campusforum.service.PostInteractionService;
import com.campusforum.service.ReplyService;
import com.campusforum.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 消息通知：评论通知 + 私信（两者分开）。
 *
 *   GET  /message                   消息通知主页（评论入口 + 私信会话列表）
 *   GET  /message/comments          评论页（收到新评论列表）
 *   GET  /message/chat?peerId=      和某个同学的私信对话
 *   GET  /message/readAllComments   评论全部已读
 *   GET  /message/readAllPrivate    私信全部已读
 *   POST /message/send              发私信
 */
public class MessageServlet extends HttpServlet {

    private final MessageService messageService = new MessageService();
    private final ReplyService replyService = new ReplyService();
    private final PostInteractionService interactionService = new PostInteractionService();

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

    /** 消息通知主页：评论入口（带未读）+ 私信会话列表。 */
    private void showCenter(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<Conversation> conversations = messageService.listConversations(me.getId());
        request.setAttribute("conversations", conversations);
        request.setAttribute("unreadPrivate", messageService.countUnreadPrivate(me.getId()));
        request.setAttribute("commentUnread", messageService.countUnreadComments(me.getId(), commentReadIds(request)));
        request.setAttribute("likeUnread", countUnread(interactionService.listLikeNotices(me.getId()), likeReadIds(request)));
        request.setAttribute("watchUnread", countUnread(interactionService.listWatchNotices(me.getId()), watchReadIds(request)));
        request.setAttribute("pageTitle", "消息通知");
        request.getRequestDispatcher("/WEB-INF/views/message/index.jsp").forward(request, response);
    }

    /** 评论页：别人对我的帖子的每条回复，都是一条“收到新评论”。 */
    private void showComments(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<Reply> comments = replyService.listRepliesToMe(me.getId());
        Set<Long> read = commentReadIds(request);
        // 打开评论页即视为已读：先记入已读集合，再渲染（当前页红点立即消失）
        for (Reply r : comments) {
            read.add(r.getId());
        }
        for (Reply r : comments) {
            r.setNoticeUnread(!read.contains(r.getId()));
        }
        request.setAttribute("comments", comments);
        request.setAttribute("commentUnread", messageService.countUnreadComments(me.getId(), read));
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
        Set<Long> read = commentReadIds(request);
        for (Reply r : replyService.listRepliesToMe(me.getId())) {
            read.add(r.getId());
        }
    }

    /** 点赞 / 插眼 通知页。 */
    private void showInteractions(HttpServletRequest request, HttpServletResponse response, boolean like)
            throws ServletException, IOException {
        User me = (User) request.getSession().getAttribute("loginUser");
        List<InteractionNotice> notices = like
                ? interactionService.listLikeNotices(me.getId())
                : interactionService.listWatchNotices(me.getId());
        Set<Long> read = like ? likeReadIds(request) : watchReadIds(request);
        // 打开点赞/插眼通知页即视为已读：先记入已读集合，再渲染
        for (InteractionNotice n : notices) {
            read.add(n.getId());
        }
        for (InteractionNotice n : notices) {
            n.setNoticeUnread(!read.contains(n.getId()));
        }
        request.setAttribute("notices", notices);
        request.setAttribute("noticeUnread", countUnread(notices, read));
        request.setAttribute("noticeName", like ? "点赞" : "插眼");
        request.setAttribute("noticeTitle", like ? "收到新点赞" : "收到新插眼");
        request.setAttribute("noticeVerb", like ? "赞了你的帖子" : "插眼了你的帖子");
        request.setAttribute("readAllUrl", like ? "/message/readAllLikes" : "/message/readAllWatches");
        request.setAttribute("pageTitle", like ? "点赞" : "插眼");
        request.getRequestDispatcher("/WEB-INF/views/message/interactions.jsp").forward(request, response);
    }

    private void markAllInteractionsRead(HttpServletRequest request, boolean like) {
        User me = (User) request.getSession().getAttribute("loginUser");
        Set<Long> read = like ? likeReadIds(request) : watchReadIds(request);
        List<InteractionNotice> notices = like
                ? interactionService.listLikeNotices(me.getId())
                : interactionService.listWatchNotices(me.getId());
        for (InteractionNotice n : notices) {
            read.add(n.getId());
        }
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

    private Set<Long> likeReadIds(HttpServletRequest request) {
        return readSet(request, "likeReadIds");
    }

    private Set<Long> watchReadIds(HttpServletRequest request) {
        return readSet(request, "watchReadIds");
    }

    @SuppressWarnings("unchecked")
    private Set<Long> readSet(HttpServletRequest request, String name) {
        HttpSession session = request.getSession();
        Object o = session.getAttribute(name);
        if (o == null) {
            Set<Long> set = new HashSet<Long>();
            session.setAttribute(name, set);
            return set;
        }
        return (Set<Long>) o;
    }

    @SuppressWarnings("unchecked")
    private Set<Long> commentReadIds(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Object o = session.getAttribute("commentReadIds");
        if (o == null) {
            Set<Long> set = new HashSet<Long>();
            session.setAttribute("commentReadIds", set);
            return set;
        }
        return (Set<Long>) o;
    }
}
