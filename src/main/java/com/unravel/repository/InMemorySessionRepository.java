package com.unravel.repository;

import com.unravel.model.Session;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemorySessionRepository implements SessionRepository {

    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();

    @Override
    public Optional<Session> findByUserId(String userId) {
        Session session = sessions.get(userId);
        if (session == null) {
            return Optional.empty();
        }
        Session touched = session.touch();
        sessions.put(userId, touched);
        return Optional.of(touched);
    }

    @Override
    public Session createOrGetSession(String userId) {
        return sessions.compute(userId, (id, existingSession) ->
                existingSession != null ? existingSession : Session.newSessionForUser(id));
    }

    @Override
    public void removeByUserId(String userId) {
        sessions.remove(userId);
    }

    @Override
    public Collection<Session> findAll() {
        return sessions.values();
    }
}
