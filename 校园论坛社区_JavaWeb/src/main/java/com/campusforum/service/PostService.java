package com.campusforum.service;

import com.campusforum.dao.BoardDao;
import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PostDao;
import com.campusforum.entity.Board;
import com.campusforum.entity.Post;
import com.campusforum.entity.SystemNotice;
import com.campusforum.entity.User;
import com.campusforum.util.PageResult;
import com.campusforum.util.SensitiveWordFilter;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 帖子业务：分页浏览、搜索、发帖（敏感词替换）、置顶、加精、删帖（作者 / 管理员权限校验）。
 */
public class PostService {

    public static final int PAGE_SIZE = 10;
    public static final int TITLE_MAX_LENGTH = 80;
    public static final int CONTENT_MAX_LENGTH = 5000;

    private final PostDao postDao = DaoFactory.postDao();
    private final BoardDao boardDao = DaoFactory.boardDao();
    private final SensitiveWordService wordService = new SensitiveWordService();

    // ------------------------------------------------------------------
    // 查询
    // ------------------------------------------------------------------

    public PageResult<Post> pageByBoard(long boardId, int pageNo) {
        long total = postDao.countByBoard(boardId);
        int page = PageResult.normalizePageNo(pageNo, total, PAGE_SIZE);
        List<Post> list = postDao.findPageByBoard(boardId, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        return new PageResult<Post>(list, page, PAGE_SIZE, total);
    }

    public PageResult<Post> search(String keyword, int pageNo) {
        String k = keyword == null ? "" : keyword.trim();
        long total = k.isEmpty() ? 0 : postDao.countByKeyword(k);
        int page = PageResult.normalizePageNo(pageNo, total, PAGE_SIZE);
        List<Post> list = total == 0 ? new ArrayList<Post>()
                : postDao.search(k, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        return new PageResult<Post>(list, page, PAGE_SIZE, total);
    }

    public List<Post> latest(int limit) {
        return postDao.findLatest(limit);
    }

    /** 全部帖子分页：按发布时间倒序，供首页“查看全部”使用。 */
    public PageResult<Post> all(int pageNo) {
        long total = postDao.countAll();
        int page = PageResult.normalizePageNo(pageNo, total, PAGE_SIZE);
        List<Post> list = postDao.findAllPage((page - 1) * PAGE_SIZE, PAGE_SIZE);
        return new PageResult<Post>(list, page, PAGE_SIZE, total);
    }

    /** 某位用户的发帖（我的页面用），按发布时间倒序。 */
    public List<Post> listByAuthor(long authorId) {
        return postDao.findByAuthor(authorId);
    }

    public long countByAuthor(long authorId) {
        return postDao.countByAuthor(authorId);
    }

    /** 详情页用：查不到或已删除返回 null；同时浏览量 +1。 */
    public Post detail(long id) {
        Post post = postDao.findById(id);
        if (post == null || post.isDeleted()) {
            return null;
        }
        postDao.incrementViewCount(id);
        return post;
    }

    public Post findById(long id) {
        return postDao.findById(id);
    }

    public long countAll() {
        return postDao.countAll();
    }

    // ------------------------------------------------------------------
    // 发帖
    // ------------------------------------------------------------------

    public CreateResult create(User author, long boardId, String title, String content) {
        if (author == null) {
            throw new IllegalArgumentException("请先登录");
        }
        String t = title == null ? "" : title.trim();
        String c = content == null ? "" : content.trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("帖子标题不能为空");
        }
        if (t.length() > TITLE_MAX_LENGTH) {
            throw new IllegalArgumentException("帖子标题不能超过 " + TITLE_MAX_LENGTH + " 个字符");
        }
        if (c.isEmpty()) {
            throw new IllegalArgumentException("帖子内容不能为空");
        }
        if (c.length() > CONTENT_MAX_LENGTH) {
            throw new IllegalArgumentException("帖子内容不能超过 " + CONTENT_MAX_LENGTH + " 个字符");
        }
        Board board = boardDao.findById(boardId);
        if (board == null) {
            throw new IllegalArgumentException("请选择有效的版块");
        }

        // 敏感词过滤：命中就替换为等长星号（标题和正文都过滤）
        SensitiveWordFilter.Result titleResult = wordService.filter(t);
        SensitiveWordFilter.Result contentResult = wordService.filter(c);
        Set<String> hitWords = new LinkedHashSet<>(titleResult.getHitWords());
        hitWords.addAll(contentResult.getHitWords());

        Post post = new Post();
        post.setBoardId(boardId);
        post.setBoardName(board.getName());
        post.setTitle(titleResult.getText());
        post.setContent(contentResult.getText());
        post.setAuthorId(author.getId());
        post.setAuthorName(author.getNickname());
        post.setPinned(false);
        post.setFeatured(false);
        post.setDeleted(false);
        post.setReplyCount(0);
        post.setViewCount(0);
        Date now = new Date();
        post.setCreatedAt(now);
        post.setUpdatedAt(now);
        postDao.insert(post);

        return new CreateResult(post, new ArrayList<>(hitWords));
    }

    // ------------------------------------------------------------------
    // 管理操作 —— 权限校验都在这里（不能只靠 JSP 隐藏按钮）
    // ------------------------------------------------------------------

    public void setPinned(long postId, boolean pinned, User operator) {
        requireAdmin(operator);
        Post post = requirePost(postId);
        if (post.isPinned() == pinned) {
            return;
        }
        SystemNotice notice = pinned ? buildNotice(post, operator, SystemNotice.TYPE_PIN,
                operator.getNickname() + " 将你的帖子设为置顶") : null;
        if (!postDao.updatePinned(postId, pinned, notice)) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
    }

    public void setFeatured(long postId, boolean featured, User operator) {
        requireAdmin(operator);
        Post post = requirePost(postId);
        if (post.isFeatured() == featured) {
            return;
        }
        SystemNotice notice = featured ? buildNotice(post, operator, SystemNotice.TYPE_FEATURE,
                operator.getNickname() + " 将你的帖子设为精华") : null;
        if (!postDao.updateFeatured(postId, featured, notice)) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
    }

    /**
     * 删帖：管理员可删任意帖子（违规帖），作者可删自己的帖子。
     * 删除是软删除（deleted = true），列表 / 详情随即不可见。
     */
    public void delete(long postId, User operator, String reason) {
        Post post = requirePost(postId);
        if (!canDelete(post, operator)) {
            throw new AccessDeniedException("只有作者本人或管理员可以删除该帖子");
        }
        String deleteReason = reason == null ? "" : reason.trim();
        SystemNotice notice = null;
        if (operator.isAdmin() && operator.getId() != post.getAuthorId()) {
            String content = operator.getNickname() + " 删除了你的帖子";
            if (!deleteReason.isEmpty()) {
                content += "，原因：" + deleteReason;
            }
            notice = buildNotice(post, operator, SystemNotice.TYPE_DELETE, content);
        }
        if (!postDao.softDelete(postId, deleteReason, operator.getNickname(), notice)) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
    }

    private SystemNotice buildNotice(Post post, User operator, String type, String content) {
        SystemNotice notice = new SystemNotice();
        notice.setUserId(post.getAuthorId());
        notice.setActorId(operator.getId());
        notice.setActorName(operator.getNickname());
        notice.setPostId(post.getId());
        notice.setPostTitle(post.getTitle());
        notice.setNoticeType(type);
        notice.setContent(content);
        notice.setRead(false);
        notice.setCreatedAt(new Date());
        return notice;
    }

    public boolean canDelete(Post post, User user) {
        if (post == null || user == null) {
            return false;
        }
        return user.isAdmin() || user.getId() == post.getAuthorId();
    }

    private Post requirePost(long postId) {
        Post post = postDao.findById(postId);
        if (post == null || post.isDeleted()) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
        return post;
    }

    private void requireAdmin(User operator) {
        if (operator == null || !operator.isAdmin()) {
            throw new AccessDeniedException("该操作仅限管理员");
        }
    }

    /** 发帖结果：新帖子 + 被替换掉的敏感词。 */
    public static class CreateResult {
        private final Post post;
        private final List<String> hitWords;

        public CreateResult(Post post, List<String> hitWords) {
            this.post = post;
            this.hitWords = hitWords;
        }

        public Post getPost() {
            return post;
        }

        public List<String> getHitWords() {
            return hitWords;
        }
    }
}
