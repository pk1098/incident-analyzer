---
name: file-upload-api
description: Implement the incident analyzer file upload REST API.
---


# Feature 01 — File Upload API

## 1. Overview

Develop a REST API that accepts one or two service log files, validates them and returns an appropriate response.

The objective of this feature is to establish the initial API contract, file upload mechanism, validation component and centralized exception handling.

## 2. Functional Requirements

- Accept a minimum of one and a maximum of two .txt files.
- Validate all submitted files.
- Return a success response if all files are valid.
- Return an appropriate error response if:
  - No files are uploaded.
  - More than two files are uploaded.
  - A file is empty.
  - A file has an unsupported format.
- Reject the entire request if any submitted file fails validation.

## 3. API Contract

| Property | Value |
| --- | --- |
| Endpoint | /api/v1/incidents/analyze |
| HTTP method | POST |
| Content type | multipart/form-data |
| Request parameter | files |
| Parameter type | `List<MultipartFile>` |
| Required | Yes |
| Minimum files | 1 |
| Maximum files | 2 |
| Supported format | .txt |

### Example Request

```bash
curl -X POST http://localhost:8080/api/v1/incidents/analyze \
  -F "files=@order-service.txt" \
  -F "files=@payment-service.txt"
```

### Success Response

HTTP Status: 200 OK

```json
{
  "message": "Files validated successfully",
  "fileCount": 2
}
```

### Error Response

HTTP Status: 400 Bad Request

```json
{
  "errorCode": "TOO_MANY_FILES",
  "message": "A maximum of two files is allowed"
}
```

## 4. Component Design

| Component | Responsibility |
| --- | --- |
| IncidentController | Receive multipart requests and return successful HTTP responses. |
| FileUploadValidator | Enforce file validation rules. |
| FileValidationException | Represent file validation failures. |
| ValidationErrorCode | Define supported validation error codes. |
| GlobalExceptionHandler | Convert exceptions into appropriate HTTP error responses. |
| ErrorResponse | Represent the standardized API error response. |

## 5. Validation Strategy

- Validation should be handled by a separate component rather than the controller.
- The validator should not contain HTTP-specific logic.
- Use fail-fast validation, where the first validation failure results in a custom exception.
- The validation method should return void and throw FileValidationException when a rule is violated.
- Handle missing multipart parameters consistently, including when Spring rejects the request before the validator executes.

## 6. Custom Exception Handling

### FileValidationException

- Extend Java's RuntimeException.
- Contain a ValidationErrorCode and an error message.
- Be thrown whenever a file validation rule is violated.

### ValidationErrorCode

Use a Java enum to represent predefined validation failures.

| Error code | HTTP status |
| --- | --- |
| NO_FILES_PROVIDED | 400 |
| TOO_MANY_FILES | 400 |
| EMPTY_FILE | 400 |
| UNSUPPORTED_FILE_FORMAT | 400 |

### ErrorResponse

Use a Java record to represent the API error response.

| Field | Type |
| --- | --- |
| errorCode | String |
| message | String |

### GlobalExceptionHandler

- Use @RestControllerAdvice for centralized exception handling.
- Use @ExceptionHandler to handle custom validation exceptions.
- Convert internal exceptions into standardized error responses.
- Map validation failures to HTTP 400 Bad Request.
- Do not expose internal stack traces to the API consumer.

## 7. Acceptance Criteria

| Test scenario | Expected result |
| --- | --- |
| One valid TXT file | 200 |
| Two valid TXT files | 200 |
| No files | 400 — NO_FILES_PROVIDED |
| Three files | 400 — TOO_MANY_FILES |
| Empty file | 400 — EMPTY_FILE |
| Unsupported file format | 400 — UNSUPPORTED_FILE_FORMAT |
| One valid and one invalid file | 400 |

## 8. Out of Scope

- Log parsing and correlation.
- AI integration.
- Incident report generation.
- File persistence.
- Frontend development.
