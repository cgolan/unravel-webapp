package com.unravel.model;

import java.time.Instant;
import java.util.UUID;

public record Session
		(
				String sessionId,
				String userId,
				Instant createdAt,
				Instant lastAccessedAt
		) {

	public static Session newSessionForUser(String userId) {
		Instant now = Instant.now();
		return new Session("SESSION_" + UUID.randomUUID(), userId, now, now);
	}

	public Session touch() {
		return new Session(sessionId, userId, createdAt, Instant.now());
	}

}
