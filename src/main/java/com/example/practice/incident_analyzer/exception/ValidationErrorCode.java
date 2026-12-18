package com.example.practice.incident_analyzer.exception;

public enum ValidationErrorCode {

    NO_FILES_PROVIDED("At least one file is required"),
    TOO_MANY_FILES("A maximum of two files is allowed"),
    EMPTY_FILE("Uploaded files must not be empty"),
    UNSUPPORTED_FILE_FORMAT("Only .txt files are supported");

    private final String message;

    ValidationErrorCode(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
