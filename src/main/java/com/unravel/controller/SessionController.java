package com.unravel.controller;

import com.unravel.model.Session;
import com.unravel.service.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService service;

    public SessionController(SessionService service) {
        this.service = service;
    }

    @PostMapping("/login/{userId}")
    public ResponseEntity<String> login(@PathVariable String userId) {
        Session session = service.login(userId);
        return ResponseEntity.ok("Login successful. Session ID: " + session.sessionId());
    }

    @PostMapping("/logout/{userId}")
    public ResponseEntity<String> logout(@PathVariable String userId) {
        service.logout(userId);
        return ResponseEntity.ok("Logout successful.");
    }

    @GetMapping("/{userId}")
    public ResponseEntity<String> getSession(@PathVariable String userId) {
        Session session = service.getSession(userId);
        return ResponseEntity.ok("Session ID for user " + userId + ": " + session.sessionId());
    }
}
