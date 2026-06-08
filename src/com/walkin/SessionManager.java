package com.walkin;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private final Map<String, Long> sessions = new ConcurrentHashMap<>();

    public String create(Long userId) {
        String id = UUID.randomUUID().toString().replace("-", "");
        sessions.put(id, userId);
        return id;
    }

    public Long userId(String sessionId) {
        return sessionId == null ? null : sessions.get(sessionId);
    }

    public void invalidate(String sessionId) {
        if (sessionId != null) sessions.remove(sessionId);
    }
}
