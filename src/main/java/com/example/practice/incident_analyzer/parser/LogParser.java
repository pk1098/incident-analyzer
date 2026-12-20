package com.example.practice.incident_analyzer.parser;

import com.example.practice.incident_analyzer.model.LogEntry;
import com.example.practice.incident_analyzer.model.MalformedLogEntry;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LogParser {

    private static final Pattern TIMESTAMP_PREFIX = Pattern.compile("^\\d{4}-");

    private static final Pattern LOG_HEADER = Pattern.compile(
            "^(?:(?<timestamp>\\S+)\\h+)?(?<logLevel>\\S+)\\h+"
                    + "\\[(?<serviceName>[^\\]]*)\\]\\h+"
                    + "\\[(?<correlationId>[^\\]]*)\\]\\h+"
                    + "(?<className>\\S+)\\h+-\\h*(?<message>.*)$");

    private static final Pattern CLASS_NAME = Pattern.compile(
            "\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*"
                    + "(?:\\.\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*)*");

    private static final Set<String> LOG_LEVELS = Set.of("TRACE", "DEBUG", "INFO", "WARN", "ERROR", "FATAL");

    public ParsedLogFile parse(InputStream inputStream) throws IOException {
        List<LogEntry> entries = new ArrayList<>();
        List<MalformedLogEntry> malformedEntries = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder currentEntry = null;
            String line;

            while ((line = reader.readLine()) != null) {
                if (currentEntry == null) {
                    currentEntry = new StringBuilder(line);
                } else if (startsNewEntry(line)) {
                    processEntry(currentEntry.toString(), entries, malformedEntries);
                    currentEntry = new StringBuilder(line);
                } else {
                    currentEntry.append('\n').append(line);
                }
            }

            if (currentEntry != null) {
                processEntry(currentEntry.toString(), entries, malformedEntries);
            }
        }

        return new ParsedLogFile(entries, malformedEntries);
    }

    private boolean startsNewEntry(String line) {
        // Recognize malformed timestamps and otherwise complete headers so they can be reported.
        return TIMESTAMP_PREFIX.matcher(line).find() || LOG_HEADER.matcher(line).matches();
    }

    private void processEntry(String content, List<LogEntry> entries,
                              List<MalformedLogEntry> malformedEntries) {
        String[] parts = content.split("\n", 2);
        Matcher matcher = LOG_HEADER.matcher(parts[0]);

        if (!matcher.matches() || matcher.group("timestamp") == null) {
            malformedEntries.add(new MalformedLogEntry(content, "Missing or invalid mandatory header fields"));
            return;
        }

        String serviceName = matcher.group("serviceName").strip();
        String correlationId = matcher.group("correlationId").strip();
        String logLevel = matcher.group("logLevel");
        String className = matcher.group("className");
        String message = matcher.group("message");

        if (serviceName.isEmpty() || correlationId.isEmpty() || message.isBlank()) {
            malformedEntries.add(new MalformedLogEntry(
                    content, "Service name, correlation ID and message must be nonempty"));
            return;
        }

        if (!LOG_LEVELS.contains(logLevel)) {
            malformedEntries.add(new MalformedLogEntry(content, "Invalid log level"));
            return;
        }

        if (!CLASS_NAME.matcher(className).matches()) {
            malformedEntries.add(new MalformedLogEntry(content, "Invalid class name"));
            return;
        }

        try {
            Instant timestamp = Instant.parse(matcher.group("timestamp"));
            String stackTrace = parts.length == 2 ? parts[1] : null;
            entries.add(new LogEntry(correlationId, serviceName, timestamp, logLevel, className, message, stackTrace));
        } catch (DateTimeParseException exception) {
            malformedEntries.add(new MalformedLogEntry(content, "Invalid timestamp"));
        }
    }

    public record ParsedLogFile(List<LogEntry> entries, List<MalformedLogEntry> malformedEntries) {
    }
}
