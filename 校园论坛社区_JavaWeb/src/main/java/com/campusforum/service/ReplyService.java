package com.campusforum.service;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PostDao;
import com.campusforum.dao.ReplyDao;
import com.campusforum.entity.Post;
import com.campusforum.entity.Reply;
import com.campusforum.entity.User;
import com.campusforum.util.SensitiveWordFilter;

import java.util.Date;
import java.util.List;

/**
 * 回复业务：回帖（敏感词替换 + 回复数统计）、删回复（作者 / 管理员权限校验）。
 */
public class ReplyService {

    public static final int CONTENT_MAX_LENGTH = 1000;

    private final ReplyDao replyDao = DaoFactory.replyDao();
    private final PostDao postDao = DaoFactory.postDao();
    private final SensitiveWordService wordService = new SensitiveWordService();

    public List<Reply> listByPost(long postId) {
        return replyDao.findByPostId(postId);
    }

    public Reply create(User user, long postId, String content) {
        if (user == null) {
            throw new IllegalArgumentException("请先登录");
        }
        Post post = postDao.findById(postId);
        if (post == null || post.isDeleted()) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
        String c = content == null ? "" : content.trim();
        if (c.isEmpty()) {
            throw new IllegalArgumentException("回复内容不能为空");
        }
        if (c.length() > CONTENT_MAX_LENGTH) {
            throw new IllegalArgumentException("回复内容不能超过 " + CONTENT_MAX_LENGTH + " 个字符");
        }

        SensitiveWordFilter.Result result = wordService.filter(c);

        Reply reply = new Reply();
        reply.setPostId(postId);
        reply.setAuthorId(user.getId());
        reply.setAuthorName(user.getNickname());
        reply.setContent(result.getText());
        reply.setFloor((int) replyDao.countByPostId(postId) + 1);
        reply.setDeleted(false);
        reply.setCreatedAt(new Date());
        replyDao.insert(reply);

        // 回复数统计：写回复后同步帖子的 replyCount
        post.setReplyCount((int) replyDao.countByPostId(postId));
        post.setUpdatedAt(new Date());
        postDao.update(post);

        return reply;
    }

    public void delete(long replyId, User operator) {
        Reply reply = replyDao.findById(replyId);
        if (reply == null || reply.isDeleted()) {
            throw new IllegalArgumentException("回复不存在或已删除");
        }
        if (operator == null || (!operator.isAdmin() && operator.getId() != reply.getAuthorId())) {
            throw new AccessDeniedException("只有作者本人或管理员可以删除该回复");
        }
        reply.setDeleted(true);
        replyDao.update(reply);

        Post post = postDao.findById(reply.getPostId());
        if (post != null) {
            post.setReplyCount((int) replyDao.countByPostId(reply.getPostId()));
            postDao.update(post);
        }
    }

    public long countAll() {
        return replyDao.countAll();
    }
}
