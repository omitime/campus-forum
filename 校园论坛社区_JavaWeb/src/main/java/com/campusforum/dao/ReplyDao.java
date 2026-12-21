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
}
