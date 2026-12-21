package com.example.practice.incident_analyzer.service;

import com.example.practice.incident_analyzer.model.LogEntry;
import com.example.practice.incident_analyzer.model.LogProcessingResult;
import com.example.practice.incident_analyzer.parser.LogParser;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogPreprocessingServiceTests {

    private final LogPreprocessingService service = new LogPreprocessingService();

    @Test
    void groupsEntriesAcrossServicesAndSortsEachCorrelationIndependently() {
        LogEntry orderReceived = entry("req-101", "order-service", "2026-12-20T10:15:20Z", "INFO");
        LogEntry paymentFailed = entry("req-101", "payment-service", "2026-12-20T10:15:21Z", "ERROR");
        LogEntry orderFailed = entry("req-101", "order-service", "2026-12-20T10:15:22Z", "ERROR");
        LogEntry secondRequest = entry("req-102", "payment-service", "2026-12-20T10:15:19Z", "WARN");
        LogEntry secondFailure = entry("req-102", "payment-service", "2026-12-20T10:15:23Z", "ERROR");
        Map<String, List<LogEntry>> logsByService = Map.of(
                "order-service", List.of(orderFailed, orderReceived),
                "payment-service", List.of(secondFailure, paymentFailed, secondRequest));

        Map<String, List<LogEntry>> correlatedLogs = service.preprocess(logsByService);

        assertEquals(Map.of(
                "req-101", List.of(orderReceived, paymentFailed, orderFailed),
                "req-102", List.of(secondRequest, secondFailure)), correlatedLogs);
        assertEquals(List.of(orderFailed, orderReceived), logsByService.get("order-service"));
    }

    @Test
    void discardsGroupsWithoutErrorsAndRetainsAllLevelsInQualifyingGroups() {
        LogEntry infoOnly = entry("req-101", "order-service", "2026-12-20T10:15:20Z", "INFO");
        LogEntry warnOnly = entry("req-101", "payment-service", "2026-12-20T10:15:21Z", "WARN");
        LogEntry debug = entry("req-102", "order-service", "2026-12-20T10:15:20Z", "DEBUG");
        LogEntry error = entry("req-102", "payment-service", "2026-12-20T10:15:21Z", "ERROR");
        LogEntry warning = entry("req-102", "order-service", "2026-12-20T10:15:22Z", "WARN");
        LogEntry fatalOnly = entry("req-103", "payment-service", "2026-12-20T10:15:23Z", "FATAL");

        Map<String, List<LogEntry>> correlatedLogs = service.preprocess(Map.of(
                "order-service", List.of(infoOnly, debug, warning),
                "payment-service", List.of(warnOnly, error, fatalOnly)));

        assertEquals(Map.of("req-102", List.of(debug, error, warning)), correlatedLogs);
    }

    @Test
    void returnsEmptyMapWhenNoCorrelationContainsErrors() {
        LogEntry info = entry("req-101", "order-service", "2026-12-20T10:15:20Z", "INFO");
        LogEntry warning = entry("req-101", "order-service", "2026-12-20T10:15:21Z", "WARN");

        assertTrue(service.preprocess(Map.of("order-service", List.of(info, warning))).isEmpty());
    }

    @Test
    void returnsEmptyMapForEmptyInput() {
        assertTrue(service.preprocess(Map.of()).isEmpty());
        assertTrue(service.preprocess(Map.of("order-service", List.of())).isEmpty());
    }

    @Test
    void preservesParsedStackTracesAndExcludesMalformedEntries() throws IOException {
        String stackTrace = "java.net.ConnectException: Connection refused\n"
                + "    at com.app.PaymentService.process(PaymentService.java:82)";
        MockMultipartFile orderLogs = logFile("order-service.txt", """
                2026-12-20T10:15:20Z INFO [order-service] [req-101] com.app.OrderService - Processing order
                2026-12-20T10:15:20Z INFO [order-service] [req-102] com.app.OrderService - Processing another order
                """);
        MockMultipartFile paymentLogs = logFile("payment-service.txt", """
                2026-12-20T10:15:21Z ERROR [payment-service] [req-101] com.app.PaymentService - Redis connection failed
                """ + stackTrace + "\n"
                + "2026-12-20T99:15:22Z ERROR [payment-service] [req-102] com.app.PaymentService - Invalid timestamp");
        LogProcessingResult parsedLogs = new LogProcessingService(new LogParser())
                .process(List.of(orderLogs, paymentLogs));

        Map<String, List<LogEntry>> correlatedLogs = service.preprocess(parsedLogs.logsByService());

        LogEntry expectedOrder = new LogEntry("req-101", "order-service", Instant.parse("2026-12-20T10:15:20Z"),
                "INFO", "com.app.OrderService", "Processing order", null);
        LogEntry expectedPayment = new LogEntry("req-101", "payment-service", Instant.parse("2026-12-20T10:15:21Z"),
                "ERROR", "com.app.PaymentService", "Redis connection failed", stackTrace);
        assertEquals(1, parsedLogs.malformedEntries().size());
        assertEquals(Map.of("req-101", List.of(expectedOrder, expectedPayment)), correlatedLogs);
    }

    private LogEntry entry(String correlationId, String serviceName, String timestamp, String logLevel) {
        return new LogEntry(correlationId, serviceName, Instant.parse(timestamp), logLevel,
                "com.app.Service", "Synthetic log entry", null);
    }

    private MockMultipartFile logFile(String filename, String content) {
        return new MockMultipartFile("files", filename, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }
}
