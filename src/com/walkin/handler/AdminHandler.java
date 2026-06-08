package com.walkin.handler;

import com.sun.net.httpserver.*;
import com.walkin.*;
import com.walkin.model.*;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class AdminHandler implements HttpHandler {

    private final DataStore store;
    private final SessionManager sessions;

    public AdminHandler(DataStore store, SessionManager sessions) {
        this.store = store;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path   = HttpUtil.path(ex);
        String method = HttpUtil.method(ex);

        if ("OPTIONS".equals(method)) { HttpUtil.options(ex); return; }

        // Auth check
        Long uid = sessions.userId(HttpUtil.sessionId(ex));
        if (uid == null) { HttpUtil.send(ex, 401, Json.err("Not authenticated")); return; }
        Optional<User> user = store.findById(uid);
        if (user.isEmpty() || !"ADMIN".equals(user.get().role)) {
            HttpUtil.send(ex, 403, Json.err("Admin access required"));
            return;
        }

        try {
            // GET /api/admin/stats
            if (path.equals("/api/admin/stats") && "GET".equals(method)) {
                HttpUtil.send(ex, 200, Json.ok(store.statsJson()));
                return;
            }

            // GET /api/admin/users
            if (path.equals("/api/admin/users") && "GET".equals(method)) {
                String arr = Json.arrRaw(store.users.stream()
                    .map(User::toJson).collect(Collectors.toList()));
                HttpUtil.send(ex, 200, Json.ok(arr));
                return;
            }

            // /api/admin/jobs  (collection)
            if (path.equals("/api/admin/jobs")) {
                if ("GET".equals(method)) {
                    String arr = Json.arrRaw(store.jobs.stream()
                        .map(Job::toJson).collect(Collectors.toList()));
                    HttpUtil.send(ex, 200, Json.ok(arr));
                } else if ("POST".equals(method)) {
                    Job j = parseJob(HttpUtil.body(ex));
                    j.id = store.nextJobId();
                    store.jobs.add(j);
                    HttpUtil.send(ex, 200, Json.ok("Job listing created", j.toJson()));
                } else {
                    HttpUtil.send(ex, 405, Json.err("Method not allowed"));
                }
                return;
            }

            // /api/admin/jobs/{id}  or  /api/admin/jobs/{id}/action
            if (path.startsWith("/api/admin/jobs/")) {
                String[] parts = path.split("/");
                long jid;
                try { jid = Long.parseLong(parts[4]); }
                catch (Exception e) { HttpUtil.send(ex, 400, Json.err("Bad job id")); return; }

                Optional<Job> jopt = store.findJob(jid);
                if (jopt.isEmpty()) { HttpUtil.send(ex, 404, Json.err("Job not found")); return; }
                Job j = jopt.get();

                if ("PUT".equals(method)) {
                    applyUpdates(j, HttpUtil.body(ex));
                    HttpUtil.send(ex, 200, Json.ok("Job updated", j.toJson()));
                } else if ("DELETE".equals(method)) {
                    store.removeJob(jid);
                    HttpUtil.send(ex, 200, Json.ok("Job deleted", "null"));
                } else if ("POST".equals(method)) {
                    String action = parts.length > 5 ? parts[5] : "";
                    if ("verify".equals(action)) {
                        j.verified = !j.verified;
                        HttpUtil.send(ex, 200, Json.ok(j.verified ? "Verified" : "Unverified", j.toJson()));
                    } else if ("expire".equals(action)) {
                        j.expired = !j.expired;
                        HttpUtil.send(ex, 200, Json.ok(j.expired ? "Expired" : "Restored", j.toJson()));
                    } else {
                        HttpUtil.send(ex, 404, Json.err("Unknown action: " + action));
                    }
                } else {
                    HttpUtil.send(ex, 405, Json.err("Method not allowed"));
                }
                return;
            }

            HttpUtil.send(ex, 404, Json.err("Not found"));

        } catch (Exception e) {
            HttpUtil.send(ex, 500, Json.err("Server error: " + e.getMessage()));
        }
    }

    private Job parseJob(String body) {
        Job j = new Job();
        j.company       = Json.field(body, "company");
        j.role          = Json.field(body, "role");
        j.location      = Json.field(body, "location");
        j.salary        = Json.field(body, "salary");
        j.type          = Json.field(body, "type");
        j.lastDate      = Json.field(body, "lastDate");
        j.time          = Json.field(body, "time");
        j.category      = Json.field(body, "category");
        j.dresscode     = Json.field(body, "dresscode");
        j.abbr          = Json.field(body, "abbr");
        j.description   = Json.field(body, "description");
        j.interviewTip  = Json.field(body, "interviewTip");
        j.salaryBenchmark = Json.field(body, "salaryBenchmark");
        if (j.salaryBenchmark == null) j.salaryBenchmark = "on-par";
        try { j.seats     = Integer.parseInt(Json.field(body, "seats")); }     catch (Exception ignored) {}
        try { j.seatsLeft = Integer.parseInt(Json.field(body, "seatsLeft")); } catch (Exception ignored) {}
        try { j.zoneId    = Integer.parseInt(Json.field(body, "zoneId")); }    catch (Exception ignored) { j.zoneId = 1; }
        try { j.distance  = Double.parseDouble(Json.field(body, "distance")); }catch (Exception ignored) { j.distance = 1.0; }
        try { j.companyRating = Double.parseDouble(Json.field(body, "companyRating")); } catch (Exception ignored) { j.companyRating = 4.0; }
        j.matchPercent = 65; j.hotScore = 0; j.goingCount = 0;
        j.verified = false; j.expired = false;
        if (j.lastDate != null) j.dates = Collections.singletonList(j.lastDate);
        return j;
    }

    private void applyUpdates(Job j, String body) {
        String v;
        if ((v = Json.field(body, "company"))     != null) j.company     = v;
        if ((v = Json.field(body, "role"))        != null) j.role        = v;
        if ((v = Json.field(body, "location"))    != null) j.location    = v;
        if ((v = Json.field(body, "salary"))      != null) j.salary      = v;
        if ((v = Json.field(body, "type"))        != null) j.type        = v;
        if ((v = Json.field(body, "time"))        != null) j.time        = v;
        if ((v = Json.field(body, "category"))    != null) j.category    = v;
        if ((v = Json.field(body, "dresscode"))   != null) j.dresscode   = v;
        if ((v = Json.field(body, "description")) != null) j.description = v;
        if ((v = Json.field(body, "interviewTip"))!= null) j.interviewTip= v;
        if ((v = Json.field(body, "lastDate"))    != null) { j.lastDate = v; j.dates = Collections.singletonList(v); }
        try { j.seats     = Integer.parseInt(Json.field(body, "seats")); }     catch (Exception ignored) {}
        try { j.seatsLeft = Integer.parseInt(Json.field(body, "seatsLeft")); } catch (Exception ignored) {}
    }
}
