package com.example.practice.incident_analyzer.parser;

import com.example.practice.incident_analyzer.model.LogEntry;
import com.example.practice.incident_analyzer.model.MalformedLogEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogParserTests {

    private static final String VALID_ENTRY =
            "2026-12-18T14:30:45.123Z INFO [order-service] [req-101] com.app.OrderController - Order received";

    private final LogParser parser = new LogParser();

    @Test
    void parsesSingleLineEntry() throws IOException {
        LogParser.ParsedLogFile result = parse(VALID_ENTRY);
        LogEntry expected = new LogEntry("req-101", "order-service", Instant.parse("2026-12-18T14:30:45.123Z"),
                "INFO", "com.app.OrderController", "Order received", null);

        assertEquals(List.of(expected), result.entries());
        assertTrue(result.malformedEntries().isEmpty());
    }

    @Test
    void preservesMultilineStackTrace() throws IOException {
        String header = "2026-12-18T14:30:46.123Z ERROR [payment-service] [req-101] "
                + "com.app.PaymentService - Redis connection failed";
        String stackTrace = "java.net.ConnectException: Connection refused\n"
                + "    at com.app.RedisClient.connect(RedisClient.java:45)\n"
                + "    at com.app.PaymentService.process(PaymentService.java:82)";

        LogParser.ParsedLogFile result = parse(header + "\n" + stackTrace);
        LogEntry expected = new LogEntry("req-101", "payment-service", Instant.parse("2026-12-18T14:30:46.123Z"),
                "ERROR", "com.app.PaymentService", "Redis connection failed", stackTrace);

        assertEquals(List.of(expected), result.entries());
        assertTrue(result.malformedEntries().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "2026-12-18T14:30:45.123Z INFO [order-service] [] com.app.OrderController - Order received",
            "2026-12-18T14:30:45.123Z INFO [ ] [req-101] com.app.OrderController - Order received",
            "2026-12-18T14:30:45.123Z INFO [order-service] [req-101] - Order received",
            "2026-12-18T14:30:45.123Z INFO [order-service] [req-101] com.app.OrderController - ",
            "2026-12-18T14:30:45.123Z [order-service] [req-101] com.app.OrderController - Order received",
            "INFO [order-service] [req-101] com.app.OrderController - Order received"
    })
    void collectsEntriesWithMissingMandatoryFields(String content) throws IOException {
        LogParser.ParsedLogFile result = parse(content);

        assertTrue(result.entries().isEmpty());
        assertEquals(1, result.malformedEntries().size());
        MalformedLogEntry malformedEntry = result.malformedEntries().getFirst();
        assertEquals(content, malformedEntry.originalContent());
        assertFalse(malformedEntry.reason().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-13-18T14:30:45.123Z", "not-a-timestamp"})
    void separatesInvalidTimestampFromPreviousValidEntry(String timestamp) throws IOException {
        String invalidEntry = timestamp + " INFO [order-service] [req-102] com.app.OrderController - Invalid time";
        LogParser.ParsedLogFile result = parse(VALID_ENTRY + "\n" + invalidEntry);

        assertEquals(1, result.entries().size());
        assertEquals(null, result.entries().getFirst().stackTrace());
        assertEquals(List.of(new MalformedLogEntry(invalidEntry, "Invalid timestamp")), result.malformedEntries());
    }

    @Test
    void collectsInvalidLogLevelAndClassName() throws IOException {
        String invalidLevel = VALID_ENTRY.replace(" INFO ", " UNKNOWN ");
        String invalidClass = VALID_ENTRY.replace("com.app.OrderController", "???");
        LogParser.ParsedLogFile result = parse(invalidLevel + "\n" + invalidClass);

        assertTrue(result.entries().isEmpty());
        assertEquals(List.of(
                new MalformedLogEntry(invalidLevel, "Invalid log level"),
                new MalformedLogEntry(invalidClass, "Invalid class name")
        ), result.malformedEntries());
    }

    @Test
    void continuesAfterMalformedEntryAndPreservesItsStackTrace() throws IOException {
        String invalidEntry = "2026-12-18T14:30:44.123Z ERROR [order-service] [] com.app.OrderController - Failed"
                + "\njava.lang.IllegalStateException: missing request\n"
                + "    at com.app.OrderController.receive(OrderController.java:12)";

        LogParser.ParsedLogFile result = parse(invalidEntry + "\n" + VALID_ENTRY);

        assertEquals(1, result.entries().size());
        assertEquals("req-101", result.entries().getFirst().correlationId());
        assertEquals(1, result.malformedEntries().size());
        assertEquals(invalidEntry, result.malformedEntries().getFirst().originalContent());
    }

    @Test
    void processesFinalEntryWithoutTrailingNewline() throws IOException {
        String finalEntry = VALID_ENTRY.replace("req-101", "req-102").replace("Order received", "Order processed");

        LogParser.ParsedLogFile result = parse(VALID_ENTRY + "\n" + finalEntry);

        assertEquals(2, result.entries().size());
        assertEquals("req-102", result.entries().getLast().correlationId());
        assertEquals("Order processed", result.entries().getLast().message());
        assertTrue(result.malformedEntries().isEmpty());
    }

    private LogParser.ParsedLogFile parse(String content) throws IOException {
        return parser.parse(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
    }
}
