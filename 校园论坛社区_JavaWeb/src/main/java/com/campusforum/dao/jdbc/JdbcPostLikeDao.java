package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.PostLikeDao;
import com.campusforum.entity.InteractionNotice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 帖子点赞表的数据访问实现（JDBC）
 */
public class JdbcPostLikeDao implements PostLikeDao {

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    public boolean exists(long postId, long userId) {
        String sql = "select count(*) from t_post_like where post_id = ? and user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询点赞状态失败", e);
        }
    }

    public long countByPost(long postId) {
        String sql = "select count(*) from t_post_like where post_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计帖子点赞数失败", e);
        }
    }

    // 批量统计一批帖子的点赞数（列表页一次查完）
    public Map<Long, Long> countByPosts(Collection<Long> postIds) {
        Map<Long, Long> result = new LinkedHashMap<Long, Long>();
        if (postIds == null || postIds.isEmpty()) {
            return result;
        }
        String sql = "select post_id, count(*) as cnt from t_post_like " +
                     "where post_id in (" + DBUtil.placeholders(postIds.size()) + ") group by post_id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int index = 1;
            for (Long postId : postIds) {
                ps.setLong(index++, postId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getLong("post_id"), rs.getLong("cnt"));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("批量统计点赞数失败", e);
        }
        return result;
    }

    // 批量查当前用户点过赞的帖子 id（列表页一次查完）
    public Set<Long> findLikedPostIds(Collection<Long> postIds, long userId) {
        Set<Long> result = new LinkedHashSet<Long>();
        if (postIds == null || postIds.isEmpty()) {
            return result;
        }
        String sql = "select post_id from t_post_like where user_id = ? " +
                     "and post_id in (" + DBUtil.placeholders(postIds.size()) + ")";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            int index = 2;
            for (Long postId : postIds) {
                ps.setLong(index++, postId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(rs.getLong("post_id"));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("批量查询点赞状态失败", e);
        }
        return result;
    }

    public void insert(long postId, long userId) {
        String sql = "insert into t_post_like(post_id, user_id) values(?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("点赞失败", e);
        }
    }

    public void delete(long postId, long userId) {
        String sql = "delete from t_post_like where post_id = ? and user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("取消点赞失败", e);
        }
    }

    public List<InteractionNotice> findNoticesToPostAuthor(long authorId) {
        String sql = "select l.id, l.user_id, u.nickname as actor_name, l.post_id, " +
                     "p.title as post_title, l.created_at " +
                     "from t_post_like l join t_post p on p.id = l.post_id " +
                     "join t_user u on u.id = l.user_id " +
                     "where p.author_id = ? and p.deleted = 0 and l.user_id <> ? " +
                     "order by l.created_at desc, l.id desc";
        List<InteractionNotice> list = new ArrayList<InteractionNotice>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, authorId);
            ps.setLong(2, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InteractionNotice n = new InteractionNotice();
                    n.setId(rs.getLong("id"));
                    n.setActorId(rs.getLong("user_id"));
                    n.setActorName(rs.getString("actor_name"));
                    n.setPostId(rs.getLong("post_id"));
                    n.setPostTitle(rs.getString("post_title"));
                    n.setCreatedAt(toDate(rs.getTimestamp("created_at")));
                    list.add(n);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询点赞通知失败", e);
        }
        return list;
    }
}
