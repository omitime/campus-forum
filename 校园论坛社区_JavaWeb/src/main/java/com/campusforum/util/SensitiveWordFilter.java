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

    private SensitiveWordFilter() {
    }

    public static Result filter(String text, List<String> words) {
        if (text == null || text.isEmpty() || words == null || words.isEmpty()) {
            return new Result(text == null ? "" : text, Collections.<String>emptyList());
        }

        Normalized normalized = normalize(text);
        String norm = normalized.text;
        boolean[] marked = new boolean[text.length()];
        Set<String> hits = new LinkedHashSet<>();

        // 长词优先，避免短词先吃掉长词的一部分
        List<String> sorted = new ArrayList<>(words);
        Collections.sort(sorted, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(normalize(b).text.length(), normalize(a).text.length());
            }
        });

        for (String word : sorted) {
            String nw = normalize(word).text;
            if (nw.isEmpty()) {
                continue;
            }
            int from = 0;
            int idx;
            while ((idx = norm.indexOf(nw, from)) >= 0) {
                for (int k = idx; k < idx + nw.length(); k++) {
                    marked[normalized.origIndex[k]] = true;
                }
                hits.add(word.trim());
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

    /** 对比用的归一化字符串（去空白 / 零宽、全角转半角、转小写）。 */
    public static String normalizeForCompare(String text) {
        return normalize(text).text;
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
