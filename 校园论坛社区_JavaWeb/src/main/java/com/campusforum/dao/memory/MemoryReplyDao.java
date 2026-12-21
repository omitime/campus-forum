package com.campusforum.dao.memory;

import com.campusforum.dao.ReplyDao;
import com.campusforum.entity.Reply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 回复 DAO 的内存实现。
 */
public class MemoryReplyDao implements ReplyDao {

    private final MemoryDatabase db = MemoryDatabase.getInstance();

    @Override
    public List<Reply> findByPostId(long postId) {
        List<Reply> list = new ArrayList<>();
        for (Reply reply : db.replies()) {
            if (reply.getPostId() == postId && !reply.isDeleted()) {
                list.add(reply);
            }
        }
        Collections.sort(list, new Comparator<Reply>() {
            @Override
            public int compare(Reply a, Reply b) {
                int c = Integer.compare(a.getFloor(), b.getFloor());
                if (c != 0) {
                    return c;
                }
                return Long.compare(a.getId(), b.getId());
            }
        });
        return list;
    }

    @Override
    public Reply findById(long id) {
        for (Reply reply : db.replies()) {
            if (reply.getId() == id) {
                return reply;
            }
        }
        return null;
    }

    @Override
    public synchronized Reply insert(Reply reply) {
        if (reply.getId() <= 0) {
            reply.setId(db.nextReplyId());
        }
        db.replies().add(reply);
        return reply;
    }

    @Override
    public synchronized void update(Reply reply) {
        List<Reply> replies = db.replies();
        for (int i = 0; i < replies.size(); i++) {
            if (replies.get(i).getId() == reply.getId()) {
                replies.set(i, reply);
                return;
            }
        }
    }

    @Override
    public long countByPostId(long postId) {
        long count = 0;
        for (Reply reply : db.replies()) {
            if (reply.getPostId() == postId && !reply.isDeleted()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public long countAll() {
        long count = 0;
        for (Reply reply : db.replies()) {
            if (!reply.isDeleted()) {
                count++;
            }
        }
        return count;
    }
}
