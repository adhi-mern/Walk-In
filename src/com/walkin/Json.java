package com.walkin;
import java.util.*;
import java.util.stream.Collectors;

public final class Json {
    private Json() {}

    public static String s(String v) {
        if (v == null) return "null";
        return "\"" + v.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n")
                       .replace("\r", "\\r")
                       .replace("\t", "\\t") + "\"";
    }

    public static String arr(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        return "[" + list.stream().map(Json::s).collect(Collectors.joining(",")) + "]";
    }

    public static String arrRaw(Collection<String> items) {
        if (items == null || items.isEmpty()) return "[]";
        return "[" + String.join(",", items) + "]";
    }

    public static String longs(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return "[]";
        return "[" + ids.stream().map(Object::toString).collect(Collectors.joining(",")) + "]";
    }

    public static String ok(String data) {
        return "{\"success\":true,\"message\":\"OK\",\"data\":" + data + "}";
    }

    public static String ok(String msg, String data) {
        return "{\"success\":true,\"message\":" + s(msg) + ",\"data\":" + data + "}";
    }

    public static String err(String msg) {
        return "{\"success\":false,\"message\":" + s(msg) + ",\"data\":null}";
    }

    public static String field(String json, String key) {
        if (json == null || key == null) return null;
        String k = "\"" + key + "\"";
        int i = json.indexOf(k);
        if (i < 0) return null;
        int colon = json.indexOf(':', i + k.length());
        if (colon < 0) return null;
        int start = colon + 1;
        while (start < json.length() && json.charAt(start) == ' ') start++;
        if (start >= json.length()) return null;
        char c = json.charAt(start);
        if (c == '"') {
            StringBuilder sb = new StringBuilder();
            int p = start + 1;
            while (p < json.length()) {
                char ch = json.charAt(p);
                if (ch == '\\' && p + 1 < json.length()) {
                    sb.append(json.charAt(p + 1)); p += 2;
                } else if (ch == '"') break;
                else { sb.append(ch); p++; }
            }
            return sb.toString();
        }
        int end = start;
        while (end < json.length() && ",}]\n".indexOf(json.charAt(end)) < 0) end++;
        return json.substring(start, end).trim();
    }
}
