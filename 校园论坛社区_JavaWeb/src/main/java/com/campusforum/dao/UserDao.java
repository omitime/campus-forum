package com.campusforum.dao;

import com.campusforum.entity.User;

import java.util.List;

/**
 * 用户数据访问接口。
 *
 * 实现见 dao.jdbc.JdbcUserDao，SQL 只写在 jdbc 包中。
 */
public interface UserDao {

    User findById(long id);

    User findByUsername(String username);

    List<User> findAll();

    User insert(User user);

    /** 更新用户信息（改昵称用）。 */
    void update(User user);

    long count();
}
