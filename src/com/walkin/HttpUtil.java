package com.walkin;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class HttpUtil {
    private HttpUtil() {}

    public static String body(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    public static void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    public static void sendHtml(HttpExchange ex, byte[] bytes, String mime) throws IOException {
        ex.getResponseHeaders().set("Content-Type", mime);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    public static void options(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        ex.sendResponseHeaders(204, -1);
    }

    public static String path(HttpExchange ex) {
        return ex.getRequestURI().getPath();
    }

    public static String method(HttpExchange ex) {
        return ex.getRequestMethod().toUpperCase();
    }

    public static String sessionId(HttpExchange ex) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) return null;
        for (String hdr : cookies) {
            for (String part : hdr.split(";")) {
                String t = part.trim();
                if (t.startsWith("WKSID=")) return t.substring(6);
            }
        }
        return null;
    }

    public static void setSessionCookie(HttpExchange ex, String sid) {
        ex.getResponseHeaders().set("Set-Cookie",
            "WKSID=" + sid + "; Path=/; HttpOnly; SameSite=Lax");
    }

    public static void clearSessionCookie(HttpExchange ex) {
        ex.getResponseHeaders().set("Set-Cookie",
            "WKSID=; Path=/; Max-Age=0; HttpOnly");
    }

    public static String lastSegment(String path) {
        String[] p = path.split("/");
        return p.length > 0 ? p[p.length - 1] : "";
    }
}
