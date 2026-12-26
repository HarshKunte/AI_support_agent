package com.trustdesk.controller;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.web.bind.annotation
        .GetMapping;

import org.springframework.web.bind.annotation
        .RequestMapping;

import org.springframework.web.bind.annotation
        .RestController;

import java.security.Principal;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(
            JdbcTemplate jdbcTemplate) {

        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public HealthResponse health(
            Principal principal) {

        Integer result =
                jdbcTemplate.queryForObject(
                        "SELECT 1",
                        Integer.class
                );

        return new HealthResponse(
                "TrustDesk",
                "UP",
                Integer.valueOf(1).equals(result)
                        ? "CONNECTED"
                        : "UNKNOWN",
                principal.getName(),
                Instant.now()
        );
    }

    public record HealthResponse(
            String application,
            String status,
            String database,
            String authenticatedUser,
            Instant timestamp
    ) {}
}