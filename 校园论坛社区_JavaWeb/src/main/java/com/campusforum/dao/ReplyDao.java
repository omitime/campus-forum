package com.campusforum.dao;

import com.campusforum.entity.Reply;

import java.util.List;

/**
 * 回复数据访问接口。
 */
public interface ReplyDao {

    List<Reply> findByPostId(long postId);

    Reply findById(long id);

    Reply insert(Reply reply);

    void update(Reply reply);

    long countByPostId(long postId);

    long countAll();

    /** 某位用户收到的回复：别人在他发的帖子下的回复（排除本人回复与已删内容）。 */
    List<Reply> findRepliesToPostAuthor(long postAuthorId);

    long countRepliesToPostAuthor(long postAuthorId);
}
