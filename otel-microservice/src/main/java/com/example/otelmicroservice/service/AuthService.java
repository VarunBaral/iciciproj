package com.example.otelmicroservice.service;

import com.example.otelmicroservice.model.User;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final Tracer tracer;
    private final Map<String, User> users = new HashMap<>();

    public AuthService(Tracer tracer) {
        this.tracer = tracer;

        // Add 5 test users
        users.put("varun", new User("varun", "pass123"));
        users.put("akash", new User("akash", "abc@123"));
        users.put("sunil", new User("sunil", "test123"));
        users.put("das", new User("das", "secure456"));
        users.put("shera", new User("shera", "dev999"));
    }

    public boolean authenticate(String username, String password) {
        Span span = tracer.spanBuilder("user_authentication").startSpan();
        try {
            span.setAttribute("username", username != null ? username : "unknown");
            User user = users.get(username);
            if (user != null && user.getPassword().equals(password)) {
                span.addEvent("User authenticated successfully: " + username);
                logger.info("User authenticated successfully: {}", username);
                return true;
            } else {
                span.addEvent("Authentication failed for: " + username);
                logger.info("Authentication failed for: {}", username);
                return false;
            }
        } finally {
            span.end();
        }
    }

    public Map<String, User> getAllUsers() {
        return users;
    }
}
