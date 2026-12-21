package com.campusforum.dao.memory;

import com.campusforum.dao.UserDao;
import com.campusforum.entity.User;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户 DAO 的内存实现（本期占位，下一阶段换 JdbcUserDao）。
 */
public class MemoryUserDao implements UserDao {

    private final MemoryDatabase db = MemoryDatabase.getInstance();

    @Override
    public User findById(long id) {
        for (User user : db.users()) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    @Override
    public User findByUsername(String username) {
        if (username == null) {
            return null;
        }
        String target = username.trim();
        for (User user : db.users()) {
            if (user.getUsername() != null && user.getUsername().equalsIgnoreCase(target)) {
                return user;
            }
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(db.users());
    }

    @Override
    public synchronized User insert(User user) {
        if (user.getId() <= 0) {
            user.setId(db.nextUserId());
        }
        db.users().add(user);
        return user;
    }

    @Override
    public long count() {
        return db.users().size();
    }

    @Override
    public synchronized void update(User user) {
        List<User> users = db.users();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == user.getId()) {
                users.set(i, user);
                return;
            }
        }
    }
}
