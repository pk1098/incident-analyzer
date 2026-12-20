package com.example.practice.incident_analyzer.service;

import com.example.practice.incident_analyzer.model.LogEntry;
import com.example.practice.incident_analyzer.model.LogProcessingResult;
import com.example.practice.incident_analyzer.model.MalformedLogEntry;
import com.example.practice.incident_analyzer.parser.LogParser;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LogProcessingService {

    private final LogParser logParser;

    public LogProcessingService(LogParser logParser) {
        this.logParser = logParser;
    }

    public LogProcessingResult process(List<MultipartFile> files) throws IOException {
        Map<String, List<LogEntry>> logsByService = new LinkedHashMap<>();
        List<MalformedLogEntry> malformedEntries = new ArrayList<>();

        for (MultipartFile file : files) {
            LogParser.ParsedLogFile parsedFile = logParser.parse(file.getInputStream());

            for (LogEntry entry : parsedFile.entries()) {
                logsByService.computeIfAbsent(entry.serviceName(), service -> new ArrayList<>()).add(entry);
            }

            malformedEntries.addAll(parsedFile.malformedEntries());
        }

        return new LogProcessingResult(logsByService, malformedEntries);
    }
}
