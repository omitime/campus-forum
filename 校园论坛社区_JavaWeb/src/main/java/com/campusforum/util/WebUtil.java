package com.campusforum.util;

import javax.servlet.http.HttpServletRequest;

/**
 * Servlet 层的小工具：参数读取与空值处理。
 */
public final class WebUtil {

    private WebUtil() {
    }

    public static String param(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static long longParam(HttpServletRequest request, String name, long defaultValue) {
        String v = request.getParameter(name);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static int intParam(HttpServletRequest request, String name, int defaultValue) {
        String v = request.getParameter(name);
        if (v == null || v.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
