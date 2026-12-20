package com.example.practice.incident_analyzer.model;

import java.time.Instant;

public record LogEntry(
        String correlationId,
        String serviceName,
        Instant timestamp,
        String logLevel,
        String className,
        String message,
        String stackTrace
) {
}
