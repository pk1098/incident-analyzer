# Feature 02 — Log Processing

## 1. Overview

Develop a log parsing component that reads uploaded service log files, extracts individual log entries and organizes them into structured Java collections for subsequent preprocessing and AI analysis.

## 2. Data Model

Represent each successfully parsed log entry using a Java record.

```java
public record LogEntry(
    String correlationId,
    String serviceName,
    Instant timestamp,
    String logLevel,
    String className,
    String message,
    String stackTrace
) {}
```

- All fields are mandatory except `stackTrace`.
- The timestamp should be converted to an `Instant`.
- The stack trace should be `null` when absent.

## 3. Functional Requirements

### Log File Parsing

- Read each log file line by line.
- Identify the start of a new log entry using the timestamp prefix.
- Lines that do not begin with a timestamp belong to the preceding log entry.
- Under the initial supported log format, these continuation lines represent the stack trace.
- Process and validate the complete previous log entry whenever a new entry begins.
- Ensure the final log entry is processed when the end of the file is reached.

### Supported Log Format

```text
<timestamp> <logLevel> [<serviceName>] [<correlationId>] <className> - <message>
```

**Example of a valid log entry:**

```text
2026-12-18T14:30:45.123Z INFO [order-service] [req-101] com.app.OrderController - Order received
```

**Example of a valid log entry with a stack trace:**

```text
2026-12-18T14:30:46.123Z ERROR [payment-service] [req-101] com.app.PaymentService - Redis connection failed
java.net.ConnectException: Connection refused
    at com.app.RedisClient.connect(RedisClient.java:45)
    at com.app.PaymentService.process(PaymentService.java:82)
```

The exception message and subsequent stack trace lines should belong to a single `LogEntry` object.

### Malformed Log Handling

- Validate all mandatory fields of each log entry.
- If a mandatory field is missing or invalid, exclude the entry from the successfully parsed logs.
- Maintain a separate collection of malformed log entries.
- Each malformed entry should contain the original log content and the reason parsing failed.
- Continue processing subsequent entries when a malformed entry is encountered.

## 4. Output Structure

Successfully parsed log entries should be grouped by service name.

```java
Map<String, List<LogEntry>>
```

Malformed entries should be maintained in a separate collection.

```java
List<MalformedLogEntry>
```

Both collections should be accessible to the next processing stage.

## 5. Component Design

| Component | Responsibility |
| --- | --- |
| LogEntry | Represent a valid log entry. |
| MalformedLogEntry | Represent a failed parsing attempt. |
| LogParser | Read and parse individual log files. |
| LogProcessingService | Process uploaded files and group valid entries by service name. |
| LogProcessingResult | Hold successful and malformed log collections. |

## 6. Acceptance Criteria

| Scenario | Expected result |
| --- | --- |
| Valid single-line entry | Successfully parsed. |
| Valid multiline entry | Parsed as one entry with an associated stack trace. |
| Missing mandatory field | Added to malformed collection. |
| Invalid timestamp | Added to malformed collection. |
| Malformed entry followed by valid entry | Processing continues. |
| Multiple entries from the same service | Grouped in the same collection. |
| Entries from different services | Grouped separately. |
| End of file reached | Final log entry processed. |

## 7. Out of Scope

- Correlation ID-based grouping.
- Chronological sorting.
- Log filtering and deduplication.
- AI integration.
- JSON serialization for AI analysis.
- Supporting multiple log formats.

## 8. Java Learning Objectives

The purpose of this feature is to learn Java fundamentals while building a functional application. Keep the implementation simple and use these concepts where appropriate rather than introducing unnecessary abstractions.

| Java concept | Application |
| --- | --- |
| InputStream | Access uploaded file contents. |
| BufferedReader | Read files line by line. |
| Try-with-resources | Manage resources. |
| Pattern and Matcher | Extract log fields. |
| StringBuilder | Assemble multiline entries. |
| Instant | Parse timestamps. |
| Records | Model log entries and results. |
| List and Map | Store and organize log entries. |

## 9. Initial Assumptions

- All valid entries have a correlation ID.
- Continuation lines represent stack traces in the initial synthetic log format. General multiline messages and additional production log formats are outside the scope of this feature.
