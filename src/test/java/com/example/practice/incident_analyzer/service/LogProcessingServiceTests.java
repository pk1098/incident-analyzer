package com.example.practice.incident_analyzer.service;

import com.example.practice.incident_analyzer.model.LogEntry;
import com.example.practice.incident_analyzer.model.LogProcessingResult;
import com.example.practice.incident_analyzer.parser.LogParser;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogProcessingServiceTests {

    private final LogProcessingService service = new LogProcessingService(new LogParser());

    @Test
    void groupsEntriesFromSameServiceAcrossFiles() throws IOException {
        MockMultipartFile first = logFile("first.txt",
                "2026-12-18T14:30:45.123Z INFO [order-service] [req-101] com.app.OrderController - Order received");
        MockMultipartFile second = logFile("second.txt",
                "2026-12-18T14:30:46.123Z INFO [order-service] [req-102] com.app.OrderController - Order placed");

        LogProcessingResult result = service.process(List.of(first, second));

        assertEquals(Set.of("order-service"), result.logsByService().keySet());
        assertEquals(List.of("req-101", "req-102"),
                result.logsByService().get("order-service").stream().map(LogEntry::correlationId).toList());
        assertTrue(result.malformedEntries().isEmpty());
    }

    @Test
    void groupsDifferentServicesAndCollectsMalformedEntriesAcrossFiles() throws IOException {
        String malformedOrder = "2026-12-18T14:30:44.123Z INFO [order-service] [] com.app.OrderController - Missing ID";
        String malformedPayment = "2026-12-18T99:30:45.123Z ERROR [payment-service] [req-101] com.app.PaymentService - Failed";
        MockMultipartFile first = logFile("first.txt", malformedOrder + "\n"
                + "2026-12-18T14:30:45.123Z INFO [order-service] [req-101] com.app.OrderController - Order received");
        MockMultipartFile second = logFile("second.txt",
                "2026-12-18T14:30:46.123Z ERROR [payment-service] [req-101] com.app.PaymentService - Redis failed"
                        + "\n" + malformedPayment);

        LogProcessingResult result = service.process(List.of(first, second));

        assertEquals(Set.of("order-service", "payment-service"), result.logsByService().keySet());
        assertEquals(1, result.logsByService().get("order-service").size());
        assertEquals(1, result.logsByService().get("payment-service").size());
        assertEquals(2, result.malformedEntries().size());
        assertEquals(malformedOrder, result.malformedEntries().getFirst().originalContent());
        assertEquals(malformedPayment, result.malformedEntries().getLast().originalContent());
    }

    private MockMultipartFile logFile(String name, String content) {
        return new MockMultipartFile("files", name, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }
}
