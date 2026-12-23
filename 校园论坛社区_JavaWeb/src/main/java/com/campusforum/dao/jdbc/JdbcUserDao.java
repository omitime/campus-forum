package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.UserDao;
import com.campusforum.entity.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户表的数据访问实现（JDBC）
 */
public class JdbcUserDao implements UserDao {

    private static final String COLUMNS =
            "select id, username, password_hash, nickname, role, created_at from t_user ";

    // 根据 id 查用户
    public User findById(long id) {
        String sql = COLUMNS + "where id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rowToUser(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询用户失败", e);
        }
    }

    // 根据用户名查用户（登录用）
    public User findByUsername(String username) {
        String sql = COLUMNS + "where username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rowToUser(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("按用户名查询用户失败", e);
        }
    }

    // 批量查用户（私信会话列表用，避免逐条查询）
    public Map<Long, User> findByIds(Collection<Long> ids) {
        Map<Long, User> result = new LinkedHashMap<Long, User>();
        if (ids == null || ids.isEmpty()) {
            return result;
        }
        String sql = COLUMNS + "where id in (" + DBUtil.placeholders(ids.size()) + ")";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int index = 1;
            for (Long id : ids) {
                ps.setLong(index++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User user = rowToUser(rs);
                    result.put(user.getId(), user);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("批量查询用户失败", e);
        }
        return result;
    }

    // 查所有用户
    public List<User> findAll() {
        List<User> list = new ArrayList<User>();
        String sql = COLUMNS + "order by id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rowToUser(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询用户列表失败", e);
        }
        return list;
    }

    // 新增用户（注册用）
    public User insert(User user) {
        String sql = "insert into t_user(username, password_hash, nickname, role) values(?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("未获取到新用户 id");
                }
                user.setId(keys.getLong(1));
            }
            return user;
        } catch (SQLException e) {
            throw new DataAccessException("注册用户失败", e);
        }
    }

    // 统计用户总数
    public long count() {
        String sql = "select count(*) from t_user";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataAccessException("统计用户数失败", e);
        }
    }

    // 更新用户信息（改昵称用）
    public void update(User user) {
        String sql = "update t_user set nickname = ?, password_hash = ?, role = ? where id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getNickname());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole());
            ps.setLong(4, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("更新用户失败", e);
        }
    }

    private User rowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setNickname(rs.getString("nickname"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(toDate(rs.getTimestamp("created_at")));
        return user;
    }

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }
}
