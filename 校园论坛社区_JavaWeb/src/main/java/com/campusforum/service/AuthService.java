package com.campusforum.service;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.UserDao;
import com.campusforum.entity.User;
import com.campusforum.util.PasswordUtil;

import java.util.Date;

/**
 * 登录 / 注册 业务。
 */
public class AuthService {

    private final UserDao userDao = DaoFactory.userDao();

    /** 校验用户名密码，成功返回 User，失败返回 null。 */
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null) {
            return null;
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    /** 注册新学生账号；校验不通过抛 IllegalArgumentException（带提示文案）。 */
    public User register(String username, String nickname, String password, String confirmPassword) {
        String u = username == null ? "" : username.trim();
        String n = nickname == null ? "" : nickname.trim();

        if (u.isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (!u.matches("[A-Za-z0-9_]{3,20}")) {
            throw new IllegalArgumentException("用户名需为 3-20 位字母、数字或下划线");
        }
        if (n.isEmpty()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        if (n.length() > 20) {
            throw new IllegalArgumentException("昵称长度不能超过 20 个字符");
        }
        if (password == null || password.length() < 6 || password.length() > 20) {
            throw new IllegalArgumentException("密码长度需为 6-20 位");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        if (userDao.findByUsername(u) != null) {
            throw new IllegalArgumentException("用户名已被注册");
        }

        User user = new User();
        user.setUsername(u);
        user.setNickname(n);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRole(User.ROLE_USER);
        user.setCreatedAt(new Date());
        return userDao.insert(user);
    }

    public long countUsers() {
        return userDao.count();
    }

    /** 修改昵称（我的页面用）：校验后更新并返回最新 User。 */
    public User updateNickname(long userId, String nickname) {
        String n = nickname == null ? "" : nickname.trim();
        if (n.isEmpty()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        if (n.length() > 20) {
            throw new IllegalArgumentException("昵称长度不能超过 20 个字符");
        }
        User user = userDao.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setNickname(n);
        userDao.update(user);
        return user;
    }
}
