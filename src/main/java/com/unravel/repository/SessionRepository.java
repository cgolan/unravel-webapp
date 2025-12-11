package com.unravel.repository;

import com.unravel.model.Session;

import java.util.Collection;
import java.util.Optional;

public interface SessionRepository {

    Optional<Session> findByUserId(String userId);

    Session createOrGetSession(String userId);

    void removeByUserId(String userId);

    Collection<Session> findAll();
}
