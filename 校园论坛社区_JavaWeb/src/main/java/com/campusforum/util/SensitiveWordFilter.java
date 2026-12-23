package com.campusforum.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 敏感词过滤核心算法：命中后把原文对应字符替换成等长的 “*”。
 *
 * 匹配前先做归一化（去空白 / 零宽字符、全角转半角、转小写），
 * 这样 “代 考”“ＤＡＩ考” 之类的写法也能命中，但替换时仍落在原文的字符位置上。
 */
public final class SensitiveWordFilter {

    /**
     * 白名单短语：这些短语里包含敏感词子串，但本身是正常表达。
     * 匹配时保护这些短语覆盖的位置，避免“现代考试”里的“代考”被误伤。
     */
    private static final String[] ALLOW_PHRASES = {
            "现代考", "古代考", "近代考", "当代考", "历代考", "世代考", "后代考",
            "年代考", "朝代考", "时代考", "替代考",
            "大麻烦", "大麻花", "大麻油", "大麻仁", "大麻子", "大麻哈",
            "办证明", "办证书", "办证大厅", "办证件", "办证中心", "办证窗口",
            "办证指南", "办证流程", "办证材料", "办证时间", "办证地点", "办证咨询",
            "代办证件", "代办证明",
            "玩具手枪", "水手枪", "手枪钻",
            "鸦片战争", "鸦片鱼"
    };

    private static final String[] ALLOW_NORMALIZED = normalizeAll(ALLOW_PHRASES);

    private SensitiveWordFilter() {
    }

    public static Result filter(String text, List<String> words) {
        return filter(text, prepare(words));
    }

    /** 预编译词表：归一化并排序，供业务层缓存后重复使用。 */
    public static Prepared prepare(List<String> words) {
        if (words == null || words.isEmpty()) {
            return new Prepared(new Word[0]);
        }
        List<Word> list = new ArrayList<Word>(words.size());
        for (String word : words) {
            if (word == null) {
                continue;
            }
            String normalized = normalize(word).text;
            if (normalized.isEmpty()) {
                continue;
            }
            list.add(new Word(word.trim(), normalized));
        }
        // 长词优先，避免短词先吃掉长词的一部分
        Collections.sort(list, new Comparator<Word>() {
            @Override
            public int compare(Word a, Word b) {
                return Integer.compare(b.normalized.length(), a.normalized.length());
            }
        });
        return new Prepared(list.toArray(new Word[list.size()]));
    }

    public static Result filter(String text, Prepared prepared) {
        if (text == null || text.isEmpty() || prepared == null || prepared.words.length == 0) {
            return new Result(text == null ? "" : text, Collections.<String>emptyList());
        }

        Normalized normalized = normalize(text);
        String norm = normalized.text;
        boolean[] marked = new boolean[text.length()];
        boolean[] allowed = allowedPositions(norm);
        Set<String> hits = new LinkedHashSet<>();

        for (Word word : prepared.words) {
            String nw = word.normalized;
            int from = 0;
            int idx;
            while ((idx = norm.indexOf(nw, from)) >= 0) {
                if (!isAllowed(allowed, idx, nw.length())) {
                    for (int k = idx; k < idx + nw.length(); k++) {
                        marked[normalized.origIndex[k]] = true;
                    }
                    hits.add(word.original);
                }
                from = idx + nw.length();
            }
        }

        if (hits.isEmpty()) {
            return new Result(text, Collections.<String>emptyList());
        }

        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            sb.append(marked[i] ? '*' : text.charAt(i));
        }
        return new Result(sb.toString(), new ArrayList<>(hits));
    }

    private static boolean[] allowedPositions(String normalizedText) {
        boolean[] allowed = new boolean[normalizedText.length()];
        for (String phrase : ALLOW_NORMALIZED) {
            if (phrase.isEmpty()) {
                continue;
            }
            int from = 0;
            int idx;
            while ((idx = normalizedText.indexOf(phrase, from)) >= 0) {
                for (int k = idx; k < idx + phrase.length(); k++) {
                    allowed[k] = true;
                }
                from = idx + phrase.length();
            }
        }
        return allowed;
    }

    private static boolean isAllowed(boolean[] allowed, int start, int length) {
        for (int i = start; i < start + length; i++) {
            if (!allowed[i]) {
                return false;
            }
        }
        return true;
    }

    /** 对比用的归一化字符串（去空白 / 零宽、全角转半角、转小写）。 */
    public static String normalizeForCompare(String text) {
        return normalize(text).text;
    }

    private static String[] normalizeAll(String[] phrases) {
        String[] result = new String[phrases.length];
        for (int i = 0; i < phrases.length; i++) {
            result[i] = normalize(phrases[i]).text;
        }
        return result;
    }

    private static Normalized normalize(String text) {
        String s = text == null ? "" : text;
        StringBuilder sb = new StringBuilder(s.length());
        int[] map = new int[s.length()];
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '\uFF01' && ch <= '\uFF5E') {
                ch = (char) (ch - 0xFEE0);
            } else if (ch == '\u3000') {
                ch = ' ';
            }
            if (Character.isWhitespace(ch)
                    || ch == '\u200B' || ch == '\u200C' || ch == '\u200D'
                    || ch == '\u200E' || ch == '\u200F' || ch == '\uFEFF') {
                continue;
            }
            sb.append(Character.toLowerCase(ch));
            map[n++] = i;
        }
        return new Normalized(sb.toString(), Arrays.copyOf(map, n));
    }

    private static final class Normalized {
        final String text;
        final int[] origIndex;

        Normalized(String text, int[] origIndex) {
            this.text = text;
            this.origIndex = origIndex;
        }
    }

    private static final class Word {
        final String original;
        final String normalized;

        Word(String original, String normalized) {
            this.original = original;
            this.normalized = normalized;
        }
    }

    /** 预编译后的词表，线程安全，可被业务层缓存。 */
    public static final class Prepared {
        private final Word[] words;

        private Prepared(Word[] words) {
            this.words = words;
        }
    }

    /** 过滤结果：text 是替换后的文本，hitWords 是命中的敏感词（去重）。 */
    public static final class Result {
        private final String text;
        private final List<String> hitWords;

        public Result(String text, List<String> hitWords) {
            this.text = text;
            this.hitWords = hitWords;
        }

        public String getText() {
            return text;
        }

        public List<String> getHitWords() {
            return hitWords;
        }

        public boolean isHit() {
            return hitWords != null && !hitWords.isEmpty();
        }
    }
}
