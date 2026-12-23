package com.campusforum.dao;

import com.campusforum.entity.User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用户数据访问接口。
 *
 * 实现见 dao.jdbc.JdbcUserDao，SQL 只写在 jdbc 包中。
 */
public interface UserDao {

    User findById(long id);

    User findByUsername(String username);

    List<User> findAll();

    /** 按 id 批量查用户，返回 id -> User，查不到的 id 不在 Map 中。 */
    Map<Long, User> findByIds(Collection<Long> ids);

    User insert(User user);

    /** 更新用户信息（改昵称用）。 */
    void update(User user);

    long count();
}
