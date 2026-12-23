package com.campusforum.service;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PrivateMessageDao;
import com.campusforum.dao.SystemNoticeDao;
import com.campusforum.dao.UserDao;
import com.campusforum.entity.Conversation;
import com.campusforum.entity.PrivateMessage;
import com.campusforum.entity.Reply;
import com.campusforum.entity.SystemNotice;
import com.campusforum.entity.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 消息通知业务：
 *   - 评论通知：别人对我帖子的回复（来自 t_reply）
 *   - 私信：同学之间的一对一私聊（来自 t_private_message）
 * 两者数据分开，页面入口也分开。
 */
public class MessageService {

    private final PrivateMessageDao privateMessageDao = DaoFactory.privateMessageDao();
    private final SystemNoticeDao systemNoticeDao = DaoFactory.systemNoticeDao();
    private final UserDao userDao = DaoFactory.userDao();
    private final ReplyService replyService = new ReplyService();
    private final SensitiveWordService wordService = new SensitiveWordService();

    // ------------------------------------------------------------------
    // 评论通知
    // ------------------------------------------------------------------

    /** 评论通知未读条数：别人对我帖子的回复里，还没读过的。 */
    public int countUnreadComments(long meId, Set<Long> readReplyIds) {
        List<Reply> list = replyService.listRepliesToMe(meId);
        int n = 0;
        for (Reply r : list) {
            if (readReplyIds == null || !readReplyIds.contains(r.getId())) {
                n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------
    // 私信
    // ------------------------------------------------------------------

    /** 私信会话列表：和我私聊过的人，按最近一条私信倒序。 */
    public List<Conversation> listConversations(long meId) {
        List<PrivateMessage> all = privateMessageDao.findRelated(meId); // 时间倒序
        Map<Long, List<PrivateMessage>> grouped = new LinkedHashMap<Long, List<PrivateMessage>>();
        for (PrivateMessage m : all) {
            long peerId = m.getFromUserId() == meId ? m.getToUserId() : m.getFromUserId();
            List<PrivateMessage> list = grouped.get(peerId);
            if (list == null) {
                list = new ArrayList<PrivateMessage>();
                grouped.put(peerId, list);
            }
            list.add(m);
        }
        List<Conversation> result = new ArrayList<Conversation>();
        Map<Long, User> peers = userDao.findByIds(grouped.keySet());
        for (Map.Entry<Long, List<PrivateMessage>> entry : grouped.entrySet()) {
            List<PrivateMessage> list = entry.getValue();
            PrivateMessage last = list.get(0);
            User peer = peers.get(entry.getKey());
            Conversation c = new Conversation();
            c.setPeerId(entry.getKey());
            c.setPeerName(peer == null ? "同学" : peer.getNickname());
            c.setAvatarText(avatarText(c.getPeerName()));
            c.setLastText(last.getContent());
            c.setTimeText(relativeTime(last.getCreatedAt()));
            int unread = 0;
            for (PrivateMessage m : list) {
                if (m.getToUserId() == meId && !m.isRead()) {
                    unread++;
                }
            }
            c.setUnreadCount(unread);
            result.add(c);
        }
        return result;
    }

    public int countUnreadPrivate(long meId) {
        return (int) privateMessageDao.countUnread(meId);
    }

    public List<PrivateMessage> listConversation(long meId, long peerId) {
        return privateMessageDao.findConversation(meId, peerId);
    }

    public String peerName(long peerId) {
        User peer = userDao.findById(peerId);
        return peer == null ? "同学" : peer.getNickname();
    }

    public void markConversationRead(long meId, long peerId) {
        privateMessageDao.markRead(meId, peerId);
    }

    public void markAllRead(long meId) {
        privateMessageDao.markAllRead(meId);
    }

    // ------------------------------------------------------------------
    // 系统通知：管理员对帖子置顶 / 加精 / 删除后写给作者
    // ------------------------------------------------------------------

    public List<SystemNotice> listSystemNotices(long meId) {
        return systemNoticeDao.findByUser(meId);
    }

    public int countUnreadSystem(long meId) {
        return (int) systemNoticeDao.countUnread(meId);
    }

    public void markAllSystemRead(long meId) {
        systemNoticeDao.markAllRead(meId);
    }

    /** 发私信：敏感词替换后落库。 */
    public PrivateMessage send(long meId, long peerId, String content) {
        String c = content == null ? "" : content.trim();
        if (c.isEmpty()) {
            throw new IllegalArgumentException("私信内容不能为空");
        }
        if (c.length() > 1000) {
            throw new IllegalArgumentException("私信内容不能超过 1000 个字符");
        }
        if (peerId == meId || userDao.findById(peerId) == null) {
            throw new IllegalArgumentException("对方用户不存在");
        }
        PrivateMessage m = new PrivateMessage();
        m.setFromUserId(meId);
        m.setToUserId(peerId);
        m.setContent(wordService.filter(c).getText());
        m.setRead(false);
        m.setCreatedAt(new Date());
        return privateMessageDao.insert(m);
    }

    private String avatarText(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }
        return name.trim().substring(0, 1);
    }

    private String relativeTime(Date date) {
        if (date == null) {
            return "";
        }
        long diff = System.currentTimeMillis() - date.getTime();
        if (diff < 60L * 1000L) {
            return "刚刚";
        }
        long minutes = diff / (60L * 1000L);
        if (minutes < 60) {
            return minutes + "分钟前";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + "小时前";
        }
        long days = hours / 24;
        if (days < 30) {
            return days + "天前";
        }
        return new SimpleDateFormat("MM-dd HH:mm").format(date);
    }
}
