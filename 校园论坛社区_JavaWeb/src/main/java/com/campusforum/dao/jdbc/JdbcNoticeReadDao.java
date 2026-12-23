package com.campusforum.dao.jdbc;

import com.campusforum.dao.NoticeReadDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 通知已读记录表的数据访问实现（JDBC）。
 * 已读状态按 (user_id, notice_type, notice_id) 持久化，跨登录有效。
 */
public class JdbcNoticeReadDao implements NoticeReadDao {

    public Set<Long> findReadIds(long userId, String noticeType) {
        Set<Long> set = new HashSet<Long>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select notice_id from t_notice_read where user_id = ? and notice_type = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setString(2, noticeType);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                set.add(rs.getLong(1));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return set;
    }

    public void markRead(long userId, String noticeType, long noticeId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert ignore into t_notice_read(user_id, notice_type, notice_id) values(?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setString(2, noticeType);
            ps.setLong(3, noticeId);
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void markAllRead(long userId, String noticeType, Collection<Long> noticeIds) {
        if (noticeIds == null || noticeIds.isEmpty()) {
            return;
        }
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert ignore into t_notice_read(user_id, notice_type, notice_id) values(?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            for (Long id : noticeIds) {
                ps.setLong(1, userId);
                ps.setString(2, noticeType);
                ps.setLong(3, id);
                ps.addBatch();
            }
            ps.executeBatch();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
