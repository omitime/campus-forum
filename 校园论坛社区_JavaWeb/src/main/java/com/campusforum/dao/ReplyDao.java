package com.campusforum.dao;

import com.campusforum.entity.Reply;

import java.util.List;

/**
 * 回复数据访问接口。
 */
public interface ReplyDao {

    List<Reply> findByPostId(long postId);

    Reply findById(long id);

    /** 新增回复并把帖子 reply_count 刷新为最新值（同一事务）。 */
    Reply insertAndRefreshPostCount(Reply reply);

    /** 软删除回复并刷新帖子 reply_count（同一事务）；回复已被删时返回 false。 */
    boolean softDeleteAndRefreshPostCount(long replyId, long postId);

    long countByPostId(long postId);

    long countAll();

    /** 某位用户收到的回复：别人在他发的帖子下的回复（排除本人回复与已删内容）。 */
    List<Reply> findRepliesToPostAuthor(long postAuthorId);

    long countRepliesToPostAuthor(long postAuthorId);
}
