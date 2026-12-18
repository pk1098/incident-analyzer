# Current Feature: File Upload API

## Status

In Progress

## Goals

- Implement `POST /api/v1/incidents/analyze` accepting one or two required `.txt` files in a multipart/form-data request using the `files` parameter of type `List<MultipartFile>`.
- Validate file count, nonempty content and supported file format for every submitted file. Reject the entire request on the first validation failure.
- Return HTTP 200 with `message: "Files validated successfully"` and `fileCount` when all files are valid.
- Return standardized HTTP 400 error responses with `errorCode` and `message` for missing files, too many files, empty files and unsupported file formats.
- Implement the specified controller, validator, custom exception, validation error enum, global exception handler and error response record.
- Verify the acceptance criteria for one and two valid files, no files, three files, an empty file, an unsupported format and a mixed valid/invalid request.

## Notes

- Specification: [Feature 01 — File Upload API](feature/01-file-upload.md).
- `IncidentController` receives multipart requests and returns successful HTTP responses.
- `FileUploadValidator` uses fail-fast validation, returns void and throws `FileValidationException` without HTTP-specific logic.
- `FileValidationException` extends `RuntimeException` and contains a `ValidationErrorCode` and message.
- `ValidationErrorCode` defines `NO_FILES_PROVIDED`, `TOO_MANY_FILES`, `EMPTY_FILE` and `UNSUPPORTED_FILE_FORMAT`. Each maps to HTTP 400.
- `GlobalExceptionHandler` uses `@RestControllerAdvice` and `@ExceptionHandler` to standardize error responses, including missing multipart parameters rejected by Spring before validation. Internal stack traces must not be exposed.
- `ErrorResponse` is a Java record with String fields `errorCode` and `message`.
- Out of scope: log parsing and correlation, AI integration, incident report generation, file persistence and frontend development.

## History

<!-- Keep this updated. Earliest to latest -->

- Project setup and boilerplate cleanup
