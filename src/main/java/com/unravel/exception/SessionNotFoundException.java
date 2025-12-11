package com.unravel.exception;

public class SessionNotFoundException extends RuntimeException {
    public SessionNotFoundException(String userId) {
        super("Session not found for user " + userId);
    }
}
