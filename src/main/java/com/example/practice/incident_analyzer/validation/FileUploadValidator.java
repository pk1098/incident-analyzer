package com.example.practice.incident_analyzer.validation;

import com.example.practice.incident_analyzer.exception.FileValidationException;
import com.example.practice.incident_analyzer.exception.ValidationErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;

@Component
public class FileUploadValidator {

    public void validate(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new FileValidationException(ValidationErrorCode.NO_FILES_PROVIDED);
        }

        if (files.size() > 2) {
            throw new FileValidationException(ValidationErrorCode.TOO_MANY_FILES);
        }

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new FileValidationException(ValidationErrorCode.EMPTY_FILE);
            }

            String filename = file.getOriginalFilename();
            if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".txt")) {
                throw new FileValidationException(ValidationErrorCode.UNSUPPORTED_FILE_FORMAT);
            }
        }
    }
}
