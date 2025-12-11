package com.unravel.service;

import com.unravel.exception.SessionNotFoundException;
import com.unravel.cache.SessionDataCache;
import com.unravel.model.Session;
import com.unravel.repository.SessionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SessionService {

    private final SessionRepository repository;

    public SessionService(SessionRepository repository) {
        this.repository = repository;
    }

    public Session login(String userId) {
        Session session = repository.createOrGetSession(userId);
        log.info("User {} logged in with session {}", userId, session.sessionId());

        // Simulate large per-session data and fix original memory leak
        SessionDataCache.putLargeSessionData(session.sessionId(), 10); // 10MB

        return session;
    }

    public void logout(String userId) {
        repository.findByUserId(userId).ifPresent(session -> {
            SessionDataCache.removeSessionData(session.sessionId());
            log.info("Removed cache for session {}", session.sessionId());
        });

        repository.removeByUserId(userId);
        log.info("User {} logged out", userId);
    }

    public Session getSession(String userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new SessionNotFoundException(userId));
    }
}
