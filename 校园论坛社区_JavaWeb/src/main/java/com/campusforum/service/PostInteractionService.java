package com.campusforum.service;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PostDao;
import com.campusforum.dao.PostLikeDao;
import com.campusforum.dao.PostWatchDao;
import com.campusforum.entity.InteractionNotice;
import com.campusforum.entity.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 帖子互动业务：点赞（toggle）和插眼（关注帖子，toggle）。
 */
public class PostInteractionService {

    private final PostLikeDao postLikeDao = DaoFactory.postLikeDao();
    private final PostWatchDao postWatchDao = DaoFactory.postWatchDao();
    private final PostDao postDao = DaoFactory.postDao();

    /** 点赞 / 取消点赞，返回操作后是否已点赞。 */
    public boolean toggleLike(long postId, long userId) {
        requirePost(postId);
        if (postLikeDao.exists(postId, userId)) {
            postLikeDao.delete(postId, userId);
            return false;
        }
        postLikeDao.insert(postId, userId);
        return true;
    }

    /** 插眼 / 取消插眼，返回操作后是否已插眼。 */
    public boolean toggleWatch(long postId, long userId) {
        requirePost(postId);
        if (postWatchDao.exists(postId, userId)) {
            postWatchDao.delete(postId, userId);
            return false;
        }
        postWatchDao.insert(postId, userId);
        return true;
    }

    /** 给一批帖子填上点赞数 / 插眼数，以及当前用户是否点过 / 插过。 */
    public void fillStates(List<Post> posts, long viewerId) {
        if (posts == null || posts.isEmpty()) {
            return;
        }
        List<Long> postIds = new ArrayList<Long>(posts.size());
        for (Post post : posts) {
            postIds.add(post.getId());
        }
        Map<Long, Long> likeCounts = postLikeDao.countByPosts(postIds);
        Map<Long, Long> watchCounts = postWatchDao.countByPosts(postIds);
        Set<Long> likedIds = viewerId > 0
                ? postLikeDao.findLikedPostIds(postIds, viewerId)
                : Collections.<Long>emptySet();
        Set<Long> watchedIds = viewerId > 0
                ? postWatchDao.findWatchedPostIds(postIds, viewerId)
                : Collections.<Long>emptySet();
        for (Post post : posts) {
            Long likes = likeCounts.get(post.getId());
            Long watches = watchCounts.get(post.getId());
            post.setLikeCount(likes == null ? 0 : likes.intValue());
            post.setWatchCount(watches == null ? 0 : watches.intValue());
            post.setLiked(likedIds.contains(post.getId()));
            post.setWatched(watchedIds.contains(post.getId()));
        }
    }

    public void fillState(Post post, long viewerId) {
        if (post == null) {
            return;
        }
        fillStates(Collections.singletonList(post), viewerId);
    }

    public List<InteractionNotice> listLikeNotices(long authorId) {
        return postLikeDao.findNoticesToPostAuthor(authorId);
    }

    public List<InteractionNotice> listWatchNotices(long authorId) {
        return postWatchDao.findNoticesToPostAuthor(authorId);
    }

    private void requirePost(long postId) {
        Post post = postDao.findById(postId);
        if (post == null || post.isDeleted()) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
    }
}
