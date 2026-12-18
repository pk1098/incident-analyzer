package com.example.practice.incident_analyzer.exception;

public class FileValidationException extends RuntimeException {

    private final ValidationErrorCode errorCode;

    public FileValidationException(ValidationErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public ValidationErrorCode getErrorCode() {
        return errorCode;
    }
}
