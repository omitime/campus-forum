package com.campusforum.dao;

import com.campusforum.entity.PrivateMessage;

import java.util.List;

/**
 * 私信数据访问接口。
 */
public interface PrivateMessageDao {

    /** 和我有关的全部私信（收发的都算），按时间倒序。 */
    List<PrivateMessage> findRelated(long userId);

    /** 我和某个人的私信对话，按时间正序。 */
    List<PrivateMessage> findConversation(long userId, long peerId);

    /** 我收到的未读私信总数。 */
    long countUnread(long userId);

    /** 把某个人发给我的私信全部标为已读。 */
    void markRead(long userId, long peerId);

    /** 把我的全部未读私信标为已读。 */
    void markAllRead(long userId);

    PrivateMessage insert(PrivateMessage message);
}
