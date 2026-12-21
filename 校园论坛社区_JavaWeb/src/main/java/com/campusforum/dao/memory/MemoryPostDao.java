package com.campusforum.dao.memory;

import com.campusforum.dao.PostDao;
import com.campusforum.entity.Post;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * 帖子 DAO 的内存实现。
 *
 * 这里实现了“置顶优先 + 时间倒序”的排序，以及 offset/limit 分页；
 * 换 JDBC 后会变成 ORDER BY pinned DESC, created_at DESC LIMIT ?, ?。
 */
public class MemoryPostDao implements PostDao {

    private final MemoryDatabase db = MemoryDatabase.getInstance();

    /** 列表排序：置顶优先 → 发布时间倒序 → id 倒序。 */
    private static final Comparator<Post> LIST_ORDER = new Comparator<Post>() {
        @Override
        public int compare(Post a, Post b) {
            if (a.isPinned() != b.isPinned()) {
                return a.isPinned() ? -1 : 1;
            }
            int c = b.getCreatedAt().compareTo(a.getCreatedAt());
            if (c != 0) {
                return c;
            }
            return Long.compare(b.getId(), a.getId());
        }
    };

    private static final Comparator<Post> TIME_ORDER = new Comparator<Post>() {
        @Override
        public int compare(Post a, Post b) {
            int c = b.getCreatedAt().compareTo(a.getCreatedAt());
            if (c != 0) {
                return c;
            }
            return Long.compare(b.getId(), a.getId());
        }
    };

    @Override
    public Post findById(long id) {
        for (Post post : db.posts()) {
            if (post.getId() == id) {
                return post;
            }
        }
        return null;
    }

    @Override
    public List<Post> findPageByBoard(long boardId, int offset, int limit) {
        List<Post> list = new ArrayList<>();
        for (Post post : db.posts()) {
            if (post.getBoardId() == boardId && !post.isDeleted()) {
                list.add(post);
            }
        }
        Collections.sort(list, LIST_ORDER);
        return page(list, offset, limit);
    }

    @Override
    public long countByBoard(long boardId) {
        long count = 0;
        for (Post post : db.posts()) {
            if (post.getBoardId() == boardId && !post.isDeleted()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public List<Post> findLatest(int limit) {
        List<Post> list = new ArrayList<>();
        for (Post post : db.posts()) {
            if (!post.isDeleted()) {
                list.add(post);
            }
        }
        Collections.sort(list, TIME_ORDER);
        return page(list, 0, limit);
    }

    @Override
    public List<Post> findAllPage(int offset, int limit) {
        List<Post> list = new ArrayList<>();
        for (Post post : db.posts()) {
            if (!post.isDeleted()) {
                list.add(post);
            }
        }
        Collections.sort(list, TIME_ORDER);
        return page(list, offset, limit);
    }

    @Override
    public List<Post> findByAuthor(long authorId) {
        List<Post> list = new ArrayList<>();
        for (Post post : db.posts()) {
            if (post.getAuthorId() == authorId && !post.isDeleted()) {
                list.add(post);
            }
        }
        Collections.sort(list, TIME_ORDER);
        return list;
    }

    @Override
    public long countByAuthor(long authorId) {
        long count = 0;
        for (Post post : db.posts()) {
            if (post.getAuthorId() == authorId && !post.isDeleted()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public List<Post> search(String keyword, int offset, int limit) {
        List<Post> list = filterByKeyword(keyword);
        Collections.sort(list, TIME_ORDER);
        return page(list, offset, limit);
    }

    @Override
    public long countByKeyword(String keyword) {
        return filterByKeyword(keyword).size();
    }

    private List<Post> filterByKeyword(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Post> list = new ArrayList<>();
        if (k.isEmpty()) {
            return list;
        }
        for (Post post : db.posts()) {
            if (post.isDeleted()) {
                continue;
            }
            String title = post.getTitle() == null ? "" : post.getTitle().toLowerCase(Locale.ROOT);
            String content = post.getContent() == null ? "" : post.getContent().toLowerCase(Locale.ROOT);
            if (title.contains(k) || content.contains(k)) {
                list.add(post);
            }
        }
        return list;
    }

    private static List<Post> page(List<Post> list, int offset, int limit) {
        int from = Math.max(0, Math.min(offset, list.size()));
        int to = Math.max(from, Math.min(from + limit, list.size()));
        return new ArrayList<>(list.subList(from, to));
    }

    @Override
    public synchronized Post insert(Post post) {
        if (post.getId() <= 0) {
            post.setId(db.nextPostId());
        }
        db.posts().add(post);
        return post;
    }

    @Override
    public synchronized void update(Post post) {
        List<Post> posts = db.posts();
        for (int i = 0; i < posts.size(); i++) {
            if (posts.get(i).getId() == post.getId()) {
                posts.set(i, post);
                return;
            }
        }
    }

    @Override
    public synchronized void incrementViewCount(long id) {
        Post post = findById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
        }
    }

    @Override
    public long countAll() {
        long count = 0;
        for (Post post : db.posts()) {
            if (!post.isDeleted()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public List<Post> findAll() {
        List<Post> list = new ArrayList<>();
        for (Post post : db.posts()) {
            if (!post.isDeleted()) {
                list.add(post);
            }
        }
        Collections.sort(list, TIME_ORDER);
        return list;
    }
}
