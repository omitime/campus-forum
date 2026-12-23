package com.campusforum.dao;

import java.util.Set;

/**
 * 通知已读记录数据访问接口。
 * noticeType 取值：comment / like / watch
 */
public interface NoticeReadDao {

    /** 某用户某类通知里，已经读过的通知 id 集合。 */
    Set<Long> findReadIds(long userId, String noticeType);

    /** 记一条通知已读。 */
    void markRead(long userId, String noticeType, long noticeId);

    /** 批量记多条通知已读。 */
    void markAllRead(long userId, String noticeType, java.util.Collection<Long> noticeIds);
}
