package com.campusforum.service;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PostDao;
import com.campusforum.dao.PostLikeDao;
import com.campusforum.dao.PostWatchDao;
import com.campusforum.entity.InteractionNotice;
import com.campusforum.entity.Post;

import java.util.List;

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
        for (Post post : posts) {
            fillState(post, viewerId);
        }
    }

    public void fillState(Post post, long viewerId) {
        if (post == null) {
            return;
        }
        post.setLikeCount((int) postLikeDao.countByPost(post.getId()));
        post.setWatchCount((int) postWatchDao.countByPost(post.getId()));
        if (viewerId > 0) {
            post.setLiked(postLikeDao.exists(post.getId(), viewerId));
            post.setWatched(postWatchDao.exists(post.getId(), viewerId));
        }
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
