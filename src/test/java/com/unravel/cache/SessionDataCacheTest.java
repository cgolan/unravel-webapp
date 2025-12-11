package com.unravel.cache;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionDataCacheTest {

    @Test
    void shouldCacheAndStoreAndRemove() {
        String sessionId = "S1";

        SessionDataCache.putLargeSessionData(sessionId, 1);
        assertEquals(1, SessionDataCache.entryCount());

        byte[] data = SessionDataCache.getSessionData(sessionId);
		assertNotNull(data);
        assertTrue(data.length > 0);

        SessionDataCache.removeSessionData(sessionId);
        assertEquals(0, SessionDataCache.entryCount());
    }
}
