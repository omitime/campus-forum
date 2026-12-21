package com.campusforum.dao.memory;

import com.campusforum.dao.SensitiveWordDao;
import com.campusforum.entity.SensitiveWord;

import java.util.ArrayList;
import java.util.List;

/**
 * 敏感词 DAO 的内存实现。
 */
public class MemorySensitiveWordDao implements SensitiveWordDao {

    private final MemoryDatabase db = MemoryDatabase.getInstance();

    @Override
    public List<SensitiveWord> findAll() {
        return new ArrayList<>(db.words());
    }

    @Override
    public SensitiveWord findById(long id) {
        for (SensitiveWord word : db.words()) {
            if (word.getId() == id) {
                return word;
            }
        }
        return null;
    }

    @Override
    public synchronized SensitiveWord insert(SensitiveWord word) {
        if (word.getId() <= 0) {
            word.setId(db.nextWordId());
        }
        db.words().add(word);
        return word;
    }

    @Override
    public synchronized boolean deleteById(long id) {
        List<SensitiveWord> words = db.words();
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).getId() == id) {
                words.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public long count() {
        return db.words().size();
    }
}
