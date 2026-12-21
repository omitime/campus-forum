package com.campusforum.dao;

import com.campusforum.entity.User;

import java.util.List;

/**
 * 用户数据访问接口。
 *
 * 本期只有内存实现（dao.memory）。下一阶段接 JDBC 时，
 * 新增 JdbcUserDao，SQL 只写在这个包里的实现类中。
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
