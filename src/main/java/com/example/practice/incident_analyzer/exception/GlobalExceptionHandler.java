package com.example.practice.incident_analyzer.exception;

import com.example.practice.incident_analyzer.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.io.IOException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FileValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleFileValidationException(FileValidationException exception) {
        return new ErrorResponse(exception.getErrorCode().name(), exception.getMessage());
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMissingFilePart(MissingServletRequestPartException exception) {
        ValidationErrorCode errorCode = ValidationErrorCode.NO_FILES_PROVIDED;
        return new ErrorResponse(errorCode.name(), errorCode.getMessage());
    }

    @ExceptionHandler(IOException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleLogReadFailure(IOException exception) {
        return new ErrorResponse("LOG_PROCESSING_FAILED", "Unable to read uploaded log files");
    }
}
