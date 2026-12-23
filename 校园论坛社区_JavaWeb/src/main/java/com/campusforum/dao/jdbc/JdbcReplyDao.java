package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.ReplyDao;
import com.campusforum.entity.Reply;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 回复表的数据访问实现（JDBC）。
 * 查询时 join 用户表带出作者昵称/用户名；收到的回复再 join 帖子表带出标题。
 * 新增/删除回复与刷新 t_post.reply_count 放在同一个数据库事务里。
 */
public class JdbcReplyDao implements ReplyDao {

    private static final String SELECT =
            "select r.id, r.post_id, r.author_id, r.content, r.floor, r.deleted, r.created_at, " +
            "u.nickname as author_name, u.username as author_username " +
            "from t_reply r left join t_user u on u.id = r.author_id ";

    // 把一行结果集转成 Reply 对象
    private Reply rowToReply(ResultSet rs) throws SQLException {
        Reply reply = new Reply();
        reply.setId(rs.getLong("id"));
        reply.setPostId(rs.getLong("post_id"));
        reply.setAuthorId(rs.getLong("author_id"));
        reply.setAuthorName(rs.getString("author_name"));
        reply.setAuthorUsername(rs.getString("author_username"));
        reply.setContent(rs.getString("content"));
        reply.setFloor(rs.getInt("floor"));
        reply.setDeleted(rs.getBoolean("deleted"));
        reply.setCreatedAt(toDate(rs.getTimestamp("created_at")));
        return reply;
    }

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    // 查某个帖子下的所有回复（按楼层）
    public List<Reply> findByPostId(long postId) {
        String sql = SELECT + "where r.post_id = ? and r.deleted = 0 order by r.floor, r.id";
        List<Reply> list = new ArrayList<Reply>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToReply(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询回复列表失败", e);
        }
        return list;
    }

    // 根据 id 查回复
    public Reply findById(long id) {
        String sql = SELECT + "where r.id = ? and r.deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rowToReply(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询回复失败", e);
        }
    }

    /**
     * 新增回复并刷新帖子回复数（同一事务）。
     * 先锁住帖子行，再取最大楼层 + 1，避免并发回复拿到相同楼层。
     */
    public Reply insertAndRefreshPostCount(final Reply reply) {
        return DBUtil.inTransaction(conn -> {
            lockPost(conn, reply.getPostId());
            reply.setFloor(nextFloor(conn, reply.getPostId()));
            String sql = "insert into t_reply(post_id, author_id, content, floor, deleted) values(?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, reply.getPostId());
                ps.setLong(2, reply.getAuthorId());
                ps.setString(3, reply.getContent());
                ps.setInt(4, reply.getFloor());
                ps.setBoolean(5, reply.isDeleted());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("未获取到新回复 id");
                    }
                    reply.setId(keys.getLong(1));
                }
            }
            refreshPostReplyCount(conn, reply.getPostId());
            return reply;
        });
    }

    // 软删除回复并刷新帖子回复数（同一事务）；回复已被删时返回 false
    public boolean softDeleteAndRefreshPostCount(final long replyId, final long postId) {
        return DBUtil.inTransaction(conn -> {
            String sql = "update t_reply set deleted = 1 where id = ? and deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, replyId);
                if (ps.executeUpdate() == 0) {
                    return Boolean.FALSE;
                }
            }
            refreshPostReplyCount(conn, postId);
            return Boolean.TRUE;
        });
    }

    private void lockPost(Connection conn, long postId) throws SQLException {
        String sql = "select id from t_post where id = ? and deleted = 0 for update";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("帖子不存在或已删除");
                }
            }
        }
    }

    private int nextFloor(Connection conn, long postId) throws SQLException {
        String sql = "select coalesce(max(floor), 0) + 1 from t_reply where post_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void refreshPostReplyCount(Connection conn, long postId) throws SQLException {
        String sql = "update t_post set reply_count = " +
                     "(select count(*) from t_reply where post_id = ? and deleted = 0) where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, postId);
            ps.executeUpdate();
        }
    }

    // 统计某个帖子的回复数
    public long countByPostId(long postId) {
        String sql = "select count(*) from t_reply where post_id = ? and deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计帖子回复数失败", e);
        }
    }

    // 统计回复总数
    public long countAll() {
        String sql = "select count(*) from t_reply where deleted = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataAccessException("统计回复总数失败", e);
        }
    }

    // 某位用户收到的回复：别人在他发的帖子下的回复（排除本人回复、已删回复、已删帖子）
    public List<Reply> findRepliesToPostAuthor(long postAuthorId) {
        String sql = "select r.id, r.post_id, r.author_id, r.content, r.floor, r.deleted, r.created_at, " +
                     "u.nickname as author_name, u.username as author_username, p.title as post_title " +
                     "from t_reply r " +
                     "join t_post p on p.id = r.post_id " +
                     "left join t_user u on u.id = r.author_id " +
                     "where p.author_id = ? and p.deleted = 0 and r.deleted = 0 and r.author_id <> ? " +
                     "order by r.created_at desc, r.id desc";
        List<Reply> list = new ArrayList<Reply>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postAuthorId);
            ps.setLong(2, postAuthorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reply reply = rowToReply(rs);
                    reply.setPostTitle(rs.getString("post_title"));
                    list.add(reply);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询收到的回复失败", e);
        }
        return list;
    }

    public long countRepliesToPostAuthor(long postAuthorId) {
        String sql = "select count(*) from t_reply r join t_post p on p.id = r.post_id " +
                     "where p.author_id = ? and p.deleted = 0 and r.deleted = 0 and r.author_id <> ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postAuthorId);
            ps.setLong(2, postAuthorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计收到的回复失败", e);
        }
    }
}
