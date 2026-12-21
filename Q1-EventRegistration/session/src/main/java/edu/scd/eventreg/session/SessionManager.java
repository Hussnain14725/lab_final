package edu.scd.eventreg.session;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Creates and looks up sessions. */
public class SessionManager {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public Session createSession(String id, String title, int capacity) {
        Session session = new Session(id, title, capacity);
        if (sessions.putIfAbsent(id, session) != null) {
            throw new IllegalArgumentException("Session already exists: " + id);
        }
        return session;
    }

    public Optional<Session> find(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public Collection<Session> all() {
        return List.copyOf(sessions.values());
    }
}
