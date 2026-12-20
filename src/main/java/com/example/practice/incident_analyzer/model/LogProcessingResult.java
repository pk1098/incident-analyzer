package com.example.practice.incident_analyzer.model;

import java.util.List;
import java.util.Map;

public record LogProcessingResult(
        Map<String, List<LogEntry>> logsByService,
        List<MalformedLogEntry> malformedEntries
) {
}
