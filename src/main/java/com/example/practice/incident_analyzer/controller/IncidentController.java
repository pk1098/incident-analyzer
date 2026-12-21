package com.example.practice.incident_analyzer.controller;

import com.example.practice.incident_analyzer.dto.FileUploadResponse;
import com.example.practice.incident_analyzer.model.LogEntry;
import com.example.practice.incident_analyzer.model.LogProcessingResult;
import com.example.practice.incident_analyzer.service.LogPreprocessingService;
import com.example.practice.incident_analyzer.service.LogProcessingService;
import com.example.practice.incident_analyzer.validation.FileUploadValidator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final FileUploadValidator fileUploadValidator;
    private final LogProcessingService logProcessingService;
    private final LogPreprocessingService logPreprocessingService;

    public IncidentController(FileUploadValidator fileUploadValidator, LogProcessingService logProcessingService,
                              LogPreprocessingService logPreprocessingService) {
        this.fileUploadValidator = fileUploadValidator;
        this.logProcessingService = logProcessingService;
        this.logPreprocessingService = logPreprocessingService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse analyze(@RequestParam("files") List<MultipartFile> files) throws IOException {
        fileUploadValidator.validate(files);
        LogProcessingResult processingResult = logProcessingService.process(files);
        Map<String, List<LogEntry>> correlatedLogs = logPreprocessingService.preprocess(processingResult.logsByService());

        if (correlatedLogs.isEmpty()) {
            return new FileUploadResponse("No errors to analyze", files.size());
        }

        return new FileUploadResponse("Files validated successfully", files.size());
    }
}
