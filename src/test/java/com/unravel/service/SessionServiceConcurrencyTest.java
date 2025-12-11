package com.unravel.service;

import com.unravel.model.Session;
import com.unravel.repository.InMemorySessionRepository;
import com.unravel.repository.SessionRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionServiceConcurrencyTest {

	@Test
	void shouldHandleConcurrentLoginAndCreateSingleSessionPerUser() throws Exception {
		SessionRepository sessionRepository = new InMemorySessionRepository();
		SessionService sessionService = new SessionService(sessionRepository);

		int threads = 50;
		try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {

			List<Future<Session>> futures = new ArrayList<>();

			for (int i = 0; i < threads; i++) {
				futures.add(executor.submit(() -> sessionService.login("user1")));
			}

			executor.shutdown();
			boolean isTerminated = executor.awaitTermination(10, TimeUnit.SECONDS);
			assertTrue(isTerminated, "Executor did not terminate in time");

			List<String> sessionIds = new ArrayList<>();
			for (Future<Session> f : futures) {
				sessionIds.add(f.get().sessionId());
			}

			String firstSession = sessionIds.getFirst();
			for (String id : sessionIds) {
				assertEquals(firstSession, id, "All logins should return the same session");
			}

			assertEquals(1, sessionRepository.findAll().size(), "Exactly one session stored");
		}
	}
}
