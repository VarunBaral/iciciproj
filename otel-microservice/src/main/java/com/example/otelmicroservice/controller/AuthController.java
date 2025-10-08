package com.example.otelmicroservice.controller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.otelmicroservice.service.AuthService;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;

@RestController
@RequestMapping("/api")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final LongCounter loginCounter;

    public AuthController(AuthService authService, Meter meter) {
        this.authService = authService;
        this.loginCounter = meter.counterBuilder("login_attempts_total")
                .setDescription("Counts total login attempts")
                .build();
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        // Add contextual info
        MDC.put("username", username != null ? username : "unknown");
        MDC.put("endpoint", "POST /api/login");

        loginCounter.add(1, Attributes.of(AttributeKey.stringKey("username"), username != null ? username : "unknown"));

        Map<String, String> response = new HashMap<>();

        try {
            boolean authenticated = authService.authenticate(username, password);

            if (authenticated) {
                MDC.put("result", "login_success");
                response.put("message", "✅ Login successful for user: " + username);
                logger.info("User authenticated successfully: {}", username);
            } else {
                MDC.put("result", "login_failed");
                response.put("message", "❌ Invalid credentials for user: " + username);
                logger.info("Authentication failed for user: {}", username);
            }
            return response;
        } finally {
            MDC.clear(); // clear context for next request
        }
    }
}
