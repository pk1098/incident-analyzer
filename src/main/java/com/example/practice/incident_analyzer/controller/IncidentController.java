package com.example.practice.incident_analyzer.controller;

import com.example.practice.incident_analyzer.dto.FileUploadResponse;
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

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final FileUploadValidator fileUploadValidator;
    private final LogProcessingService logProcessingService;

    public IncidentController(FileUploadValidator fileUploadValidator, LogProcessingService logProcessingService) {
        this.fileUploadValidator = fileUploadValidator;
        this.logProcessingService = logProcessingService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse analyze(@RequestParam("files") List<MultipartFile> files) throws IOException {
        fileUploadValidator.validate(files);
        logProcessingService.process(files);
        return new FileUploadResponse("Files validated successfully", files.size());
    }
}
