package com.campusforum.service;

import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.SensitiveWordDao;
import com.campusforum.entity.SensitiveWord;
import com.campusforum.entity.User;
import com.campusforum.util.SensitiveWordFilter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 敏感词业务：词表维护（管理员）+ 文本过滤（发帖 / 回帖调用）。
 */
public class SensitiveWordService {

    public static final int WORD_MAX_LENGTH = 20;

    // 词表预编译后缓存在内存；管理员增删时失效，直接改数据库后需重启或触发一次增删
    private static volatile SensitiveWordFilter.Prepared cachedWords;

    private final SensitiveWordDao wordDao = DaoFactory.sensitiveWordDao();

    public List<SensitiveWord> listAll() {
        return wordDao.findAll();
    }

    /** 对文本做敏感词替换，返回替换后的文本和命中的词。 */
    public SensitiveWordFilter.Result filter(String text) {
        return SensitiveWordFilter.filter(text, preparedWords());
    }

    private SensitiveWordFilter.Prepared preparedWords() {
        SensitiveWordFilter.Prepared prepared = cachedWords;
        if (prepared != null) {
            return prepared;
        }
        synchronized (SensitiveWordService.class) {
            prepared = cachedWords;
            if (prepared == null) {
                List<String> words = new ArrayList<>();
                for (SensitiveWord w : wordDao.findAll()) {
                    words.add(w.getWord());
                }
                prepared = SensitiveWordFilter.prepare(words);
                cachedWords = prepared;
            }
        }
        return prepared;
    }

    public void add(String word, User operator) {
        requireAdmin(operator);
        String w = word == null ? "" : word.trim();
        if (w.isEmpty()) {
            throw new IllegalArgumentException("请输入要屏蔽的敏感词");
        }
        if (w.length() > WORD_MAX_LENGTH) {
            throw new IllegalArgumentException("单个敏感词不能超过 " + WORD_MAX_LENGTH + " 个字符");
        }
        String normalized = SensitiveWordFilter.normalizeForCompare(w);
        for (SensitiveWord existing : wordDao.findAll()) {
            if (SensitiveWordFilter.normalizeForCompare(existing.getWord()).equals(normalized)) {
                throw new IllegalArgumentException("该敏感词已在词表中");
            }
        }
        SensitiveWord entity = new SensitiveWord();
        entity.setWord(w);
        entity.setCreatedAt(new Date());
        wordDao.insert(entity);
        invalidateCache();
    }

    public void delete(long id, User operator) {
        requireAdmin(operator);
        SensitiveWord word = wordDao.findById(id);
        if (word == null) {
            throw new IllegalArgumentException("该敏感词不存在");
        }
        if (!wordDao.deleteById(id)) {
            throw new IllegalArgumentException("该敏感词不存在");
        }
        invalidateCache();
    }

    private static void invalidateCache() {
        synchronized (SensitiveWordService.class) {
            cachedWords = null;
        }
    }

    public long count() {
        return wordDao.count();
    }

    private void requireAdmin(User operator) {
        if (operator == null || !operator.isAdmin()) {
            throw new AccessDeniedException("该操作仅限管理员");
        }
    }
}
