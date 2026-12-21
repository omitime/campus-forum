package com.campusforum.dao.jdbc;

import com.campusforum.dao.UserDao;
import com.campusforum.entity.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 用户表的数据访问实现（JDBC）
 */
public class JdbcUserDao implements UserDao {

    // 根据 id 查用户
    public User findById(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, username, password_hash, nickname, role, created_at from t_user where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            User user = null;
            if (rs.next()) {
                user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setNickname(rs.getString("nickname"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(toDate(rs.getTimestamp("created_at")));
            }
            rs.close();
            ps.close();
            conn.close();
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 根据用户名查用户（登录用）
    public User findByUsername(String username) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, username, password_hash, nickname, role, created_at from t_user where username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            User user = null;
            if (rs.next()) {
                user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setNickname(rs.getString("nickname"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(toDate(rs.getTimestamp("created_at")));
            }
            rs.close();
            ps.close();
            conn.close();
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 查所有用户
    public List<User> findAll() {
        List<User> list = new ArrayList<User>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, username, password_hash, nickname, role, created_at from t_user order by id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setNickname(rs.getString("nickname"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(toDate(rs.getTimestamp("created_at")));
                list.add(user);
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 新增用户（注册用）
    public User insert(User user) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert into t_user(username, password_hash, nickname, role) values(?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                user.setId(keys.getLong(1));
            }
            keys.close();
            ps.close();
            conn.close();
            return user;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 统计用户总数
    public long count() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_user";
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

    // 更新用户信息（改昵称用）
    public void update(User user) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "update t_user set nickname = ?, password_hash = ?, role = ? where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getNickname());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole());
            ps.setLong(4, user.getId());
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }
}
