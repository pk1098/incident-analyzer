package com.example.practice.incident_analyzer.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentControllerTests {

    private static final String ENDPOINT = "/api/v1/incidents/analyze";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void acceptsOneValidTextFile() throws Exception {
        mockMvc.perform(multipart(ENDPOINT).file(logFile("order-service.txt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Files validated successfully"))
                .andExpect(jsonPath("$.fileCount").value(1));
    }

    @Test
    void acceptsTwoValidTextFiles() throws Exception {
        mockMvc.perform(multipart(ENDPOINT)
                        .file(logFile("order-service.txt"))
                        .file(logFile("payment-service.txt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Files validated successfully"))
                .andExpect(jsonPath("$.fileCount").value(2));
    }

    @Test
    void returnsNoErrorsToAnalyzeWhenAllGroupsLackErrors() throws Exception {
        MockMultipartFile orderLogs = logFile("order-service.txt",
                "2026-12-20T10:15:20Z INFO [order-service] [req-101] com.app.OrderService - Order received");
        MockMultipartFile paymentLogs = logFile("payment-service.txt",
                "2026-12-20T10:15:21Z WARN [payment-service] [req-101] com.app.PaymentService - Slow response");

        mockMvc.perform(multipart(ENDPOINT).file(orderLogs).file(paymentLogs))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("No errors to analyze"))
                .andExpect(jsonPath("$.fileCount").value(2));
    }

    @Test
    void returnsNoErrorsToAnalyzeWhenOnlyMalformedErrorsExist() throws Exception {
        MockMultipartFile malformed = logFile("order-service.txt",
                "2026-12-20T99:15:20Z ERROR [order-service] [req-101] com.app.OrderService - Invalid time");

        mockMvc.perform(multipart(ENDPOINT).file(malformed))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("No errors to analyze"))
                .andExpect(jsonPath("$.fileCount").value(1));
    }

    @Test
    void rejectsRequestWithoutFiles() throws Exception {
        mockMvc.perform(multipart(ENDPOINT))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("NO_FILES_PROVIDED"))
                .andExpect(jsonPath("$.message").value("At least one file is required"));
    }

    @Test
    void rejectsMoreThanTwoFiles() throws Exception {
        mockMvc.perform(multipart(ENDPOINT)
                        .file(logFile("order-service.txt"))
                        .file(logFile("payment-service.txt"))
                        .file(logFile("inventory-service.txt")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("TOO_MANY_FILES"))
                .andExpect(jsonPath("$.message").value("A maximum of two files is allowed"));
    }

    @Test
    void rejectsEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "files", "order-service.txt", "text/plain", new byte[0]);

        mockMvc.perform(multipart(ENDPOINT).file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("EMPTY_FILE"))
                .andExpect(jsonPath("$.message").value("Uploaded files must not be empty"));
    }

    @Test
    void rejectsUnsupportedFileFormat() throws Exception {
        mockMvc.perform(multipart(ENDPOINT).file(logFile("order-service.csv")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("UNSUPPORTED_FILE_FORMAT"))
                .andExpect(jsonPath("$.message").value("Only .txt files are supported"));
    }

    @Test
    void rejectsEntireRequestWhenOneFileIsInvalid() throws Exception {
        mockMvc.perform(multipart(ENDPOINT)
                        .file(logFile("order-service.txt"))
                        .file(logFile("payment-service.csv")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("UNSUPPORTED_FILE_FORMAT"))
                .andExpect(jsonPath("$.message").value("Only .txt files are supported"));
    }

    @Test
    void acceptsTextFileWithUppercaseExtension() throws Exception {
        mockMvc.perform(multipart(ENDPOINT).file(logFile("order-service.TXT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileCount").value(1));
    }

    @Test
    void returnsErrorWhenLogFileCannotBeRead() throws Exception {
        MockMultipartFile unreadableFile = new MockMultipartFile(
                "files", "order-service.txt", "text/plain", new byte[]{1}) {
            @Override
            public InputStream getInputStream() throws IOException {
                throw new IOException("Simulated read failure");
            }
        };

        mockMvc.perform(multipart(ENDPOINT).file(unreadableFile))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("LOG_PROCESSING_FAILED"))
                .andExpect(jsonPath("$.message").value("Unable to read uploaded log files"));
    }

    private MockMultipartFile logFile(String filename) {
        String serviceName = filename.substring(0, filename.lastIndexOf('.'));
        String content = "2026-12-20T10:15:20Z ERROR [" + serviceName
                + "] [req-101] com.app.Service - Synthetic error";
        return logFile(filename, content);
    }

    private MockMultipartFile logFile(String filename, String content) {
        return new MockMultipartFile("files", filename, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }
}
