package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.PostWatchDao;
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
 * 帖子插眼表的数据访问实现（JDBC）
 */
public class JdbcPostWatchDao implements PostWatchDao {

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    public boolean exists(long postId, long userId) {
        String sql = "select count(*) from t_post_watch where post_id = ? and user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询插眼状态失败", e);
        }
    }

    public long countByPost(long postId) {
        String sql = "select count(*) from t_post_watch where post_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计帖子插眼数失败", e);
        }
    }

    // 批量统计一批帖子的插眼数（列表页一次查完）
    public Map<Long, Long> countByPosts(Collection<Long> postIds) {
        Map<Long, Long> result = new LinkedHashMap<Long, Long>();
        if (postIds == null || postIds.isEmpty()) {
            return result;
        }
        String sql = "select post_id, count(*) as cnt from t_post_watch " +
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
            throw new DataAccessException("批量统计插眼数失败", e);
        }
        return result;
    }

    // 批量查当前用户插眼过的帖子 id（列表页一次查完）
    public Set<Long> findWatchedPostIds(Collection<Long> postIds, long userId) {
        Set<Long> result = new LinkedHashSet<Long>();
        if (postIds == null || postIds.isEmpty()) {
            return result;
        }
        String sql = "select post_id from t_post_watch where user_id = ? " +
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
            throw new DataAccessException("批量查询插眼状态失败", e);
        }
        return result;
    }

    public void insert(long postId, long userId) {
        String sql = "insert into t_post_watch(post_id, user_id) values(?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("插眼失败", e);
        }
    }

    public void delete(long postId, long userId) {
        String sql = "delete from t_post_watch where post_id = ? and user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("取消插眼失败", e);
        }
    }

    public List<InteractionNotice> findNoticesToPostAuthor(long authorId) {
        String sql = "select w.id, w.user_id, u.nickname as actor_name, w.post_id, " +
                     "p.title as post_title, w.created_at " +
                     "from t_post_watch w join t_post p on p.id = w.post_id " +
                     "join t_user u on u.id = w.user_id " +
                     "where p.author_id = ? and p.deleted = 0 and w.user_id <> ? " +
                     "order by w.created_at desc, w.id desc";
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
            throw new DataAccessException("查询插眼通知失败", e);
        }
        return list;
    }
}
