package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.SystemNoticeDao;
import com.campusforum.entity.SystemNotice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统通知表的数据访问实现（JDBC）。
 * 通知的写入在帖子状态变更的同一事务里完成，见 JdbcPostDao.updateWithNotice。
 */
public class JdbcSystemNoticeDao implements SystemNoticeDao {

    private static final String SELECT =
            "select id, user_id, actor_id, actor_name, post_id, post_title, " +
            "notice_type, content, is_read, created_at from t_system_notice ";

    public List<SystemNotice> findByUser(long userId) {
        String sql = SELECT + "where user_id = ? order by created_at desc, id desc";
        List<SystemNotice> list = new ArrayList<SystemNotice>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rowToNotice(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询系统通知失败", e);
        }
        return list;
    }

    public long countUnread(long userId) {
        String sql = "select count(*) from t_system_notice where user_id = ? and is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("统计未读系统通知失败", e);
        }
    }

    public void markAllRead(long userId) {
        String sql = "update t_system_notice set is_read = 1 where user_id = ? and is_read = 0";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("标记系统通知已读失败", e);
        }
    }

    private SystemNotice rowToNotice(ResultSet rs) throws SQLException {
        SystemNotice n = new SystemNotice();
        n.setId(rs.getLong("id"));
        n.setUserId(rs.getLong("user_id"));
        n.setActorId(rs.getLong("actor_id"));
        n.setActorName(rs.getString("actor_name"));
        n.setPostId(rs.getLong("post_id"));
        n.setPostTitle(rs.getString("post_title"));
        n.setNoticeType(rs.getString("notice_type"));
        n.setContent(rs.getString("content"));
        n.setRead(rs.getBoolean("is_read"));
        n.setCreatedAt(toDate(rs.getTimestamp("created_at")));
        return n;
    }

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }
}
