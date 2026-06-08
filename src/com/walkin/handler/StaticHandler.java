package com.walkin.handler;

import com.sun.net.httpserver.*;
import com.walkin.HttpUtil;
import java.io.*;

public class StaticHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            ex.sendResponseHeaders(405, -1);
            return;
        }

        String path = ex.getRequestURI().getPath();

        // Route: anything without a "." (file extension) → serve index.html (SPA)
        if (path.equals("/") || !path.contains(".")) {
            path = "/static/index.html";
        } else {
            path = "/static" + path;
        }

        try (InputStream is = StaticHandler.class.getResourceAsStream(path)) {
            if (is == null) {
                // Fallback to index.html for unknown paths
                serveIndex(ex);
                return;
            }
            byte[] bytes = is.readAllBytes();
            HttpUtil.sendHtml(ex, bytes, getMime(path));
        }
    }

    private void serveIndex(HttpExchange ex) throws IOException {
        try (InputStream is = StaticHandler.class.getResourceAsStream("/static/index.html")) {
            if (is == null) { ex.sendResponseHeaders(404, -1); return; }
            byte[] bytes = is.readAllBytes();
            HttpUtil.sendHtml(ex, bytes, "text/html; charset=utf-8");
        }
    }

    private String getMime(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".css"))  return "text/css";
        if (path.endsWith(".js"))   return "application/javascript";
        if (path.endsWith(".png"))  return "image/png";
        if (path.endsWith(".ico"))  return "image/x-icon";
        if (path.endsWith(".svg"))  return "image/svg+xml";
        return "application/octet-stream";
    }
}
