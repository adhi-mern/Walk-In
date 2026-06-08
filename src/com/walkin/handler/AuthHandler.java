package com.walkin.handler;

import com.sun.net.httpserver.*;
import com.walkin.*;
import com.walkin.model.User;
import java.io.IOException;
import java.util.Optional;

public class AuthHandler implements HttpHandler {

    private final DataStore store;
    private final SessionManager sessions;

    public AuthHandler(DataStore store, SessionManager sessions) {
        this.store = store;
        this.sessions = sessions;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path   = HttpUtil.path(ex);
        String method = HttpUtil.method(ex);

        if ("OPTIONS".equals(method)) { HttpUtil.options(ex); return; }

        try {
            if      (path.endsWith("/login")    && "POST".equals(method)) login(ex, false);
            else if (path.endsWith("/admin")    && "POST".equals(method)) login(ex, true);
            else if (path.endsWith("/register") && "POST".equals(method)) register(ex);
            else if (path.endsWith("/logout")   && "POST".equals(method)) logout(ex);
            else if (path.endsWith("/me")       && "GET".equals(method))  me(ex);
            else HttpUtil.send(ex, 404, Json.err("Not found"));
        } catch (Exception e) {
            HttpUtil.send(ex, 500, Json.err("Server error: " + e.getMessage()));
        }
    }

    private void login(HttpExchange ex, boolean adminMode) throws IOException {
        String body = HttpUtil.body(ex);
        String email    = Json.field(body, "email");
        String password = Json.field(body, "password");

        if (adminMode) {
            String key = Json.field(body, "secretKey");
            if (!DataStore.ADMIN_SECRET.equals(key)) {
                HttpUtil.send(ex, 401, Json.err("Invalid secret key."));
                return;
            }
        }

        Optional<User> found = store.findByEmail(email);
        if (found.isEmpty() || !found.get().password.equals(password)) {
            HttpUtil.send(ex, 401, Json.err("Invalid email or password."));
            return;
        }

        User u = found.get();
        if (adminMode  && !"ADMIN".equals(u.role)) { HttpUtil.send(ex, 403, Json.err("Not an admin account.")); return; }
        if (!adminMode &&  "ADMIN".equals(u.role)) { HttpUtil.send(ex, 403, Json.err("Please use the Admin login portal.")); return; }

        String sid = sessions.create(u.id);
        HttpUtil.setSessionCookie(ex, sid);
        HttpUtil.send(ex, 200, Json.ok("Login successful", u.toJson()));
    }

    private void register(HttpExchange ex) throws IOException {
        String body     = HttpUtil.body(ex);
        String name     = Json.field(body, "name");
        String email    = Json.field(body, "email");
        String password = Json.field(body, "password");

        if (name == null || name.isBlank() || email == null || email.isBlank() || password == null || password.isBlank()) {
            HttpUtil.send(ex, 400, Json.err("Name, email and password are all required."));
            return;
        }
        if (store.findByEmail(email).isPresent()) {
            HttpUtil.send(ex, 400, Json.err("An account with this email already exists."));
            return;
        }

        User u = new User(null, name.trim(), email.trim(), password, "USER", "", "2026-05-27");
        store.addUser(u);

        String sid = sessions.create(u.id);
        HttpUtil.setSessionCookie(ex, sid);
        HttpUtil.send(ex, 200, Json.ok("Registered successfully", u.toJson()));
    }

    private void logout(HttpExchange ex) throws IOException {
        sessions.invalidate(HttpUtil.sessionId(ex));
        HttpUtil.clearSessionCookie(ex);
        HttpUtil.send(ex, 200, Json.ok("Logged out", "null"));
    }

    private void me(HttpExchange ex) throws IOException {
        Long uid = sessions.userId(HttpUtil.sessionId(ex));
        if (uid == null) { HttpUtil.send(ex, 401, Json.err("Not authenticated")); return; }
        Optional<User> u = store.findById(uid);
        if (u.isEmpty()) { HttpUtil.send(ex, 401, Json.err("Session expired")); return; }
        HttpUtil.send(ex, 200, Json.ok(u.get().toJson()));
    }
}
