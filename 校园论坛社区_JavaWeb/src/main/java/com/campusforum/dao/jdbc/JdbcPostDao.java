package com.campusforum.dao.jdbc;

import com.campusforum.dao.PostDao;
import com.campusforum.entity.Post;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 帖子表的数据访问实现（JDBC）
 * 排序规则：置顶的排前面，然后按发帖时间倒序，再按 id 倒序
 */
public class JdbcPostDao implements PostDao {

    // 把一行结果集转成 Post 对象
    private Post rowToPost(ResultSet rs) throws Exception {
        Post post = new Post();
        post.setId(rs.getLong("id"));
        post.setBoardId(rs.getLong("board_id"));
        post.setTitle(rs.getString("title"));
        post.setContent(rs.getString("content"));
        post.setAuthorId(rs.getLong("author_id"));
        post.setPinned(rs.getBoolean("pinned"));
        post.setFeatured(rs.getBoolean("featured"));
        post.setDeleted(rs.getBoolean("deleted"));
        post.setReplyCount(rs.getInt("reply_count"));
        post.setViewCount(rs.getInt("view_count"));
        post.setDeleteReason(rs.getString("delete_reason"));
        post.setDeletedByName(rs.getString("deleted_by_name"));
        post.setCreatedAt(toDate(rs.getTimestamp("created_at")));
        post.setUpdatedAt(toDate(rs.getTimestamp("updated_at")));
        return post;
    }

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    // 根据 id 查帖子（排除已删除的）
    public Post findById(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_post where id = ? and deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            Post post = null;
            if (rs.next()) {
                post = rowToPost(rs);
            }
            rs.close();
            ps.close();
            conn.close();
            return post;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 分页查某个版块下的帖子
    public List<Post> findPageByBoard(long boardId, int offset, int limit) {
        List<Post> list = new ArrayList<Post>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_post where board_id = ? and deleted = 0 " +
                         "order by pinned desc, created_at desc, id desc limit ? offset ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, boardId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 统计某个版块的帖子数
    public long countByBoard(long boardId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_post where board_id = ? and deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, boardId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            long n = rs.getLong(1);
            rs.close();
            ps.close();
            conn.close();
            return n;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 查最新的若干条帖子（首页用）
    public List<Post> findLatest(int limit) {
        List<Post> list = new ArrayList<Post>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_post where deleted = 0 order by created_at desc, id desc limit ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 分页查全站帖子（首页“查看全部”用），按发布时间倒序
    public List<Post> findAllPage(int offset, int limit) {
        List<Post> list = new ArrayList<Post>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_post where deleted = 0 order by created_at desc, id desc limit ? offset ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 查某个作者发的全部帖子（我的页面用），按发布时间倒序
    public List<Post> findByAuthor(long authorId) {
        List<Post> list = new ArrayList<Post>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_post where author_id = ? and deleted = 0 order by created_at desc, id desc";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, authorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 统计某个作者的帖子数
    public long countByAuthor(long authorId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_post where author_id = ? and deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, authorId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            long n = rs.getLong(1);
            rs.close();
            ps.close();
            conn.close();
            return n;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 按关键字搜索帖子（标题或正文）
    public List<Post> search(String keyword, int offset, int limit) {
        List<Post> list = new ArrayList<Post>();
        try {
            Connection conn = DBUtil.getConnection();
            String like = "%" + keyword + "%";
            String sql = "select * from t_post where deleted = 0 and (title like ? or content like ?) " +
                         "order by pinned desc, created_at desc, id desc limit ? offset ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setInt(3, limit);
            ps.setInt(4, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 统计搜索结果条数
    public long countByKeyword(String keyword) {
        try {
            Connection conn = DBUtil.getConnection();
            String like = "%" + keyword + "%";
            String sql = "select count(*) from t_post where deleted = 0 and (title like ? or content like ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            rs.next();
            long n = rs.getLong(1);
            rs.close();
            ps.close();
            conn.close();
            return n;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 新增帖子
    public Post insert(Post post) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert into t_post(board_id, title, content, author_id, pinned, featured, deleted, reply_count, view_count) " +
                         "values(?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, post.getBoardId());
            ps.setString(2, post.getTitle());
            ps.setString(3, post.getContent());
            ps.setLong(4, post.getAuthorId());
            ps.setBoolean(5, post.isPinned());
            ps.setBoolean(6, post.isFeatured());
            ps.setBoolean(7, post.isDeleted());
            ps.setInt(8, post.getReplyCount());
            ps.setInt(9, post.getViewCount());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                post.setId(keys.getLong(1));
            }
            keys.close();
            ps.close();
            conn.close();
            return post;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 更新帖子
    public void update(Post post) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "update t_post set title = ?, content = ?, pinned = ?, featured = ?, deleted = ?, " +
                         "reply_count = ?, view_count = ?, delete_reason = ?, deleted_by_name = ? where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getContent());
            ps.setBoolean(3, post.isPinned());
            ps.setBoolean(4, post.isFeatured());
            ps.setBoolean(5, post.isDeleted());
            ps.setInt(6, post.getReplyCount());
            ps.setInt(7, post.getViewCount());
            ps.setString(8, post.getDeleteReason());
            ps.setString(9, post.getDeletedByName());
            ps.setLong(10, post.getId());
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 浏览量加一
    public void incrementViewCount(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "update t_post set view_count = view_count + 1 where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 统计帖子总数
    public long countAll() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_post where deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            rs.next();
            long n = rs.getLong(1);
            rs.close();
            ps.close();
            conn.close();
            return n;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 查所有帖子
    public List<Post> findAll() {
        List<Post> list = new ArrayList<Post>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_post where deleted = 0 order by pinned desc, created_at desc, id desc";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
