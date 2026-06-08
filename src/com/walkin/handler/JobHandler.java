package com.walkin.handler;

import com.sun.net.httpserver.*;
import com.walkin.*;
import java.io.IOException;
import java.util.stream.Collectors;

public class JobHandler implements HttpHandler {

    private final DataStore store;
    private final SessionManager sessions;

    public JobHandler(DataStore store, SessionManager sessions) {
        this.store = store;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path   = HttpUtil.path(ex);
        String method = HttpUtil.method(ex);

        if ("OPTIONS".equals(method)) { HttpUtil.options(ex); return; }

        Long uid = sessions.userId(HttpUtil.sessionId(ex));

        try {
            // GET /api/jobs  — all active jobs
            if (path.equals("/api/jobs") && "GET".equals(method)) {
                String arr = Json.arrRaw(store.active().stream()
                    .map(j -> j.toJson()).collect(Collectors.toList()));
                HttpUtil.send(ex, 200, Json.ok(arr));
                return;
            }

            // GET /api/jobs/zones
            if (path.equals("/api/jobs/zones") && "GET".equals(method)) {
                String arr = Json.arrRaw(store.zones.stream()
                    .map(z -> z.toJson()).collect(Collectors.toList()));
                HttpUtil.send(ex, 200, Json.ok(arr));
                return;
            }

            // GET /api/jobs/my/state  — current user's saved + going sets
            if (path.equals("/api/jobs/my/state") && "GET".equals(method)) {
                if (uid == null) {
                    HttpUtil.send(ex, 200, Json.ok("{\"saved\":[],\"going\":[]}"));
                    return;
                }
                String resp = "{\"saved\":" + Json.longs(store.getSaved(uid)) +
                              ",\"going\":" + Json.longs(store.getGoing(uid)) + "}";
                HttpUtil.send(ex, 200, Json.ok(resp));
                return;
            }

            // POST /api/jobs/{id}/save  or  /api/jobs/{id}/going
            if ("POST".equals(method)) {
                String[] parts = path.split("/");  // ["","api","jobs","42","save"]
                if (parts.length >= 5) {
                    long jid;
                    try { jid = Long.parseLong(parts[3]); }
                    catch (NumberFormatException e) { HttpUtil.send(ex, 400, Json.err("Bad job id")); return; }

                    if (uid == null) { HttpUtil.send(ex, 401, Json.err("Please log in first.")); return; }

                    String action = parts[4];
                    if ("save".equals(action)) {
                        boolean saved = store.toggleSaved(uid, jid);
                        HttpUtil.send(ex, 200, Json.ok(saved ? "Saved" : "Removed from saved",
                            "{\"saved\":" + saved + "}"));
                    } else if ("going".equals(action)) {
                        boolean going = store.toggleGoing(uid, jid);
                        HttpUtil.send(ex, 200, Json.ok(going ? "RSVP confirmed" : "RSVP cancelled",
                            "{\"going\":" + going + "}"));
                    } else {
                        HttpUtil.send(ex, 404, Json.err("Unknown action: " + action));
                    }
                    return;
                }
            }

            HttpUtil.send(ex, 404, Json.err("Not found"));

        } catch (Exception e) {
            HttpUtil.send(ex, 500, Json.err("Server error: " + e.getMessage()));
        }
    }
}
