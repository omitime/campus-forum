package com.campusforum.dao;

import com.campusforum.entity.InteractionNotice;

import java.util.List;

/**
 * 帖子插眼（关注帖子）数据访问接口。
 */
public interface PostWatchDao {

    boolean exists(long postId, long userId);

    long countByPost(long postId);

    void insert(long postId, long userId);

    void delete(long postId, long userId);

    /** 别人给我帖子的插眼（插眼通知），按时间倒序。 */
    List<InteractionNotice> findNoticesToPostAuthor(long authorId);
}
