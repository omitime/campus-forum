package com.campusforum.dao;

import com.campusforum.entity.SystemNotice;

import java.util.List;

/**
 * 系统通知数据访问接口。
 */
public interface SystemNoticeDao {

    /** 某用户收到的系统通知，按时间倒序。 */
    List<SystemNotice> findByUser(long userId);

    /** 某用户的未读系统通知数。 */
    long countUnread(long userId);

    /** 把某用户的系统通知全部标为已读。 */
    void markAllRead(long userId);
}
