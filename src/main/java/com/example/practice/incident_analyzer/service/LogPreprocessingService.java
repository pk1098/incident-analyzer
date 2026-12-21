package com.example.practice.incident_analyzer.service;

import com.example.practice.incident_analyzer.model.LogEntry;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LogPreprocessingService {

    public Map<String, List<LogEntry>> preprocess(Map<String, List<LogEntry>> logsByService) {
        Map<String, List<LogEntry>> logsByCorrelationId = logsByService.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(LogEntry::correlationId));

        return logsByCorrelationId.entrySet().stream()
                .filter(group -> group.getValue().stream().anyMatch(entry -> "ERROR".equals(entry.logLevel())))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        group -> group.getValue().stream()
                                .sorted(Comparator.comparing(LogEntry::timestamp))
                                .toList()));
    }
}
