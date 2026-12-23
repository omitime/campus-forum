package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.PostDao;
import com.campusforum.entity.Post;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 帖子表的数据访问实现（JDBC）。
 * 列表/详情查询直接 join 版块表和用户表，一次带出版块名、作者昵称和用户名，避免逐条补查。
 * 排序规则：置顶的排前面，然后按发帖时间倒序，再按 id 倒序。
 */
public class JdbcPostDao implements PostDao {

    private static final String SELECT =
            "select p.id, p.board_id, p.title, p.content, p.author_id, " +
            "p.pinned, p.featured, p.deleted, p.reply_count, p.view_count, " +
            "p.delete_reason, p.deleted_by_name, p.created_at, p.updated_at, " +
            "b.name as board_name, u.nickname as author_name, u.username as author_username " +
            "from t_post p " +
            "left join t_board b on b.id = p.board_id " +
            "left join t_user u on u.id = p.author_id ";

    // 把一行结果集转成 Post 对象
    private Post rowToPost(ResultSet rs) throws SQLException {
        Post post = new Post();
        post.setId(rs.getLong("id"));
        post.setBoardId(rs.getLong("board_id"));
        post.setBoardName(rs.getString("board_name"));
        post.setTitle(rs.getString("title"));
        post.setContent(rs.getString("content"));
        post.setAuthorId(rs.getLong("author_id"));
        post.setAuthorName(rs.getString("author_name"));
        post.setAuthorUsername(rs.getString("author_username"));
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
        String sql = SELECT + "where p.id = ? and p.deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rowToPost(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询帖子失败", e);
        }
    }

    // 分页查某个版块下的帖子
    public List<Post> findPageByBoard(long boardId, int offset, int limit) {
        String sql = SELECT + "where p.board_id = ? and p.deleted = 0 " +
                     "order by p.pinned desc, p.created_at desc, p.id desc limit ? offset ?";
        List<Post> list = new ArrayList<Post>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, boardId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToPost(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询版块帖子列表失败", e);
        }
        return list;
    }

    // 统计某个版块的帖子数
    public long countByBoard(long boardId) {
        String sql = "select count(*) from t_post where board_id = ? and deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, boardId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计版块帖子数失败", e);
        }
    }

    // 查最新的若干条帖子（首页用）
    public List<Post> findLatest(int limit) {
        String sql = SELECT + "where p.deleted = 0 order by p.created_at desc, p.id desc limit ?";
        List<Post> list = new ArrayList<Post>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToPost(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询最新帖子失败", e);
        }
        return list;
    }

    // 分页查全站帖子（首页“查看全部”用），按发布时间倒序
    public List<Post> findAllPage(int offset, int limit) {
        String sql = SELECT + "where p.deleted = 0 order by p.created_at desc, p.id desc limit ? offset ?";
        List<Post> list = new ArrayList<Post>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToPost(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询全部帖子失败", e);
        }
        return list;
    }

    // 查某个作者发的全部帖子（我的页面用），按发布时间倒序
    public List<Post> findByAuthor(long authorId) {
        String sql = SELECT + "where p.author_id = ? and p.deleted = 0 " +
                     "order by p.created_at desc, p.id desc";
        List<Post> list = new ArrayList<Post>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToPost(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询作者帖子失败", e);
        }
        return list;
    }

    // 统计某个作者的帖子数
    public long countByAuthor(long authorId) {
        String sql = "select count(*) from t_post where author_id = ? and deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计作者帖子数失败", e);
        }
    }

    // 按关键字搜索帖子（标题或正文）
    public List<Post> search(String keyword, int offset, int limit) {
        String sql = SELECT + "where p.deleted = 0 and (p.title like ? or p.content like ?) " +
                     "order by p.pinned desc, p.created_at desc, p.id desc limit ? offset ?";
        List<Post> list = new ArrayList<Post>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setInt(3, limit);
            ps.setInt(4, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToPost(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("搜索帖子失败", e);
        }
        return list;
    }

    // 统计搜索结果条数
    public long countByKeyword(String keyword) {
        String sql = "select count(*) from t_post where deleted = 0 and (title like ? or content like ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计搜索结果失败", e);
        }
    }

    // 新增帖子
    public Post insert(Post post) {
        String sql = "insert into t_post(board_id, title, content, author_id, pinned, featured, " +
                     "deleted, reply_count, view_count) values(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("未获取到新帖子 id");
                }
                post.setId(keys.getLong(1));
            }
            return post;
        } catch (SQLException e) {
            throw new DataAccessException("保存帖子失败", e);
        }
    }

    // 更新帖子
    public void update(Post post) {
        String sql = "update t_post set title = ?, content = ?, pinned = ?, featured = ?, deleted = ?, " +
                     "reply_count = ?, view_count = ?, delete_reason = ?, deleted_by_name = ? where id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        } catch (SQLException e) {
            throw new DataAccessException("更新帖子失败", e);
        }
    }

    // 浏览量加一
    public void incrementViewCount(long id) {
        String sql = "update t_post set view_count = view_count + 1 where id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("更新浏览量失败", e);
        }
    }

    // 统计帖子总数
    public long countAll() {
        String sql = "select count(*) from t_post where deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataAccessException("统计帖子总数失败", e);
        }
    }

    // 查所有帖子
    public List<Post> findAll() {
        String sql = SELECT + "where p.deleted = 0 order by p.pinned desc, p.created_at desc, p.id desc";
        List<Post> list = new ArrayList<Post>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rowToPost(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询帖子列表失败", e);
        }
        return list;
    }
}
