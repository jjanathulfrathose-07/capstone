package com.janathulfrathose.janathulfrathosemart.util;

/**
 * HTML escaping for any value rendered outside JSTL's c:out. Keeps
 * user-supplied content from becoming markup (XSS defence).
 */
public final class StringEscapeUtil {

    private StringEscapeUtil() {
    }

    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}