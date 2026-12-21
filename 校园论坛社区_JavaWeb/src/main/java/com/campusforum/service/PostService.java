package com.campusforum.service;

import com.campusforum.dao.BoardDao;
import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PostDao;
import com.campusforum.dao.UserDao;
import com.campusforum.entity.Board;
import com.campusforum.entity.Post;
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
    private final UserDao userDao = DaoFactory.userDao();
    private final SensitiveWordService wordService = new SensitiveWordService();

    // ------------------------------------------------------------------
    // 查询
    // ------------------------------------------------------------------

    public PageResult<Post> pageByBoard(long boardId, int pageNo) {
        long total = postDao.countByBoard(boardId);
        int page = PageResult.normalizePageNo(pageNo, total, PAGE_SIZE);
        List<Post> list = postDao.findPageByBoard(boardId, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        decorate(list);
        return new PageResult<Post>(list, page, PAGE_SIZE, total);
    }

    public PageResult<Post> search(String keyword, int pageNo) {
        String k = keyword == null ? "" : keyword.trim();
        long total = k.isEmpty() ? 0 : postDao.countByKeyword(k);
        int page = PageResult.normalizePageNo(pageNo, total, PAGE_SIZE);
        List<Post> list = total == 0 ? new ArrayList<Post>()
                : postDao.search(k, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        decorate(list);
        return new PageResult<Post>(list, page, PAGE_SIZE, total);
    }

    public List<Post> latest(int limit) {
        List<Post> list = postDao.findLatest(limit);
        decorate(list);
        return list;
    }

    /** 全部帖子分页：按发布时间倒序，供首页“查看全部”使用。 */
    public PageResult<Post> all(int pageNo) {
        long total = postDao.countAll();
        int page = PageResult.normalizePageNo(pageNo, total, PAGE_SIZE);
        List<Post> list = postDao.findAllPage((page - 1) * PAGE_SIZE, PAGE_SIZE);
        decorate(list);
        return new PageResult<Post>(list, page, PAGE_SIZE, total);
    }

    /** 某位用户的发帖（我的页面用），按发布时间倒序。 */
    public List<Post> listByAuthor(long authorId) {
        List<Post> list = postDao.findByAuthor(authorId);
        decorate(list);
        return list;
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
        decorate(post);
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
        post.setPinned(pinned);
        post.setUpdatedAt(new Date());
        postDao.update(post);
    }

    public void setFeatured(long postId, boolean featured, User operator) {
        requireAdmin(operator);
        Post post = requirePost(postId);
        post.setFeatured(featured);
        post.setUpdatedAt(new Date());
        postDao.update(post);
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
        post.setDeleted(true);
        post.setDeleteReason(reason == null ? "" : reason.trim());
        post.setDeletedByName(operator.getNickname());
        post.setUpdatedAt(new Date());
        postDao.update(post);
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

    private void decorate(List<Post> list) {
        for (Post post : list) {
            decorate(post);
        }
    }

    private void decorate(Post post) {
        Board board = boardDao.findById(post.getBoardId());
        if (board != null) {
            post.setBoardName(board.getName());
        }
        User author = userDao.findById(post.getAuthorId());
        if (author != null) {
            post.setAuthorName(author.getNickname());
            post.setAuthorUsername(author.getUsername());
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
