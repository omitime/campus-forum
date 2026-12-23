package com.campusforum.dao;

import com.campusforum.entity.InteractionNotice;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 帖子点赞数据访问接口。
 */
public interface PostLikeDao {

    boolean exists(long postId, long userId);

    long countByPost(long postId);

    /** 批量统计帖子点赞数，返回 postId -> 数量，没有点赞的帖子不在 Map 中。 */
    Map<Long, Long> countByPosts(Collection<Long> postIds);

    /** 当前用户在指定帖子中点赞过的帖子 id 集合。 */
    Set<Long> findLikedPostIds(Collection<Long> postIds, long userId);

    void insert(long postId, long userId);

    void delete(long postId, long userId);

    /** 别人给我帖子的点赞（点赞通知），按时间倒序。 */
    List<InteractionNotice> findNoticesToPostAuthor(long authorId);
}
