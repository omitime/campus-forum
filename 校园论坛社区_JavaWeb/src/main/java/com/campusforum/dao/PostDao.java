package com.campusforum.dao;

import com.campusforum.entity.Post;
import com.campusforum.entity.SystemNotice;

import java.util.List;

/**
 * 帖子数据访问接口。
 *
 * 约定：除 findById 外，所有查询都排除 deleted = true 的帖子。
 * 列表排序：置顶优先 → 发布时间倒序 → id 倒序。
 */
public interface PostDao {

    Post findById(long id);

    List<Post> findPageByBoard(long boardId, int offset, int limit);

    long countByBoard(long boardId);

    List<Post> findLatest(int limit);

    /** 全站帖子分页（排除已删除），按发布时间倒序。 */
    List<Post> findAllPage(int offset, int limit);

    /** 某位作者的全部帖子（排除已删除），按发布时间倒序（我的页面用）。 */
    List<Post> findByAuthor(long authorId);

    long countByAuthor(long authorId);

    List<Post> search(String keyword, int offset, int limit);

    long countByKeyword(String keyword);

    Post insert(Post post);

    /** 更新置顶状态；notice 不为 null 时在同一事务里写入系统通知。 */
    boolean updatePinned(long postId, boolean pinned, SystemNotice notice);

    /** 更新加精状态；notice 不为 null 时在同一事务里写入系统通知。 */
    boolean updateFeatured(long postId, boolean featured, SystemNotice notice);

    /** 软删除帖子；notice 不为 null 时在同一事务里写入系统通知。 */
    boolean softDelete(long postId, String reason, String deletedByName, SystemNotice notice);

    void incrementViewCount(long id);

    long countAll();

    List<Post> findAll();
}
