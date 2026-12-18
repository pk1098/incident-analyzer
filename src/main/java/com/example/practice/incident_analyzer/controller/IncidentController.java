package com.example.practice.incident_analyzer.controller;

import com.example.practice.incident_analyzer.dto.FileUploadResponse;
import com.example.practice.incident_analyzer.validation.FileUploadValidator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final FileUploadValidator fileUploadValidator;

    public IncidentController(FileUploadValidator fileUploadValidator) {
        this.fileUploadValidator = fileUploadValidator;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FileUploadResponse analyze(@RequestParam("files") List<MultipartFile> files) {
        fileUploadValidator.validate(files);
        return new FileUploadResponse("Files validated successfully", files.size());
    }
}
