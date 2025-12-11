package com.unravel.cache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Objects.requireNonNull;

public final class SessionDataCache {

    private static final int MAX_ENTRIES = 1000;

    private static final Map<String, byte[]> CACHE = new ConcurrentHashMap<>();

    private SessionDataCache() {
    }

    public static void putLargeSessionData(String sessionId, int megabytes) {
        requireNonNull(sessionId, "sessionId must not be null");
        byte[] data = new byte[megabytes * 1024 * 1024];

        CACHE.put(sessionId, data);
        enforceSizeLimit();
    }

    public static byte[] getSessionData(String sessionId) {
        return CACHE.get(sessionId);
    }

    public static void removeSessionData(String sessionId) {
        CACHE.remove(sessionId);
    }

    public static int entryCount() {
        return CACHE.size();
    }

    public static long totalBytes() {
        return CACHE.values().stream()
                .mapToLong(a -> a == null ? 0 : a.length)
                .sum();
    }

    private static void enforceSizeLimit() {
        if (CACHE.size() <= MAX_ENTRIES) {
            return;
        }
        var iterator = CACHE.keySet().iterator();
        while (CACHE.size() > MAX_ENTRIES && iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
    }
}
