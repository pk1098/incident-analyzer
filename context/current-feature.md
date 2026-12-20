# Current Feature: Log Processing

## Status

In Progress

## Goals

- Implement a log parser that reads uploaded service log files line by line, identifies new entries by timestamp prefix and assembles continuation lines into the preceding entry's stack trace.
- Model successfully parsed entries using a Java record `LogEntry` with all mandatory fields validated and an `Instant` timestamp. Set `stackTrace` to null when absent.
- Process and validate each complete entry when a new entry begins and process the final entry at end of file.
- Collect malformed entries with their original content and parsing failure reason, and continue parsing subsequent entries.
- Implement `LogProcessingService` to process uploaded files and group valid entries by service name in a `Map<String, List<LogEntry>>`.
- Expose valid and malformed collections through `LogProcessingResult`, using `List<MalformedLogEntry>` for malformed entries.
- Verify all eight acceptance scenarios: single-line and multiline entries, missing mandatory fields, invalid timestamps, malformed entries followed by valid entries, grouping entries from the same service, grouping entries from different services, and processing the final entry at end of file.

## Notes

- Specification: [Feature 02 — Log Processing](feature/02-log-processing.md).
- Supported format: `<timestamp> <logLevel> [<serviceName>] [<correlationId>] <className> - <message>`.
- `LogEntry` fields: `String correlationId`, `String serviceName`, `Instant timestamp`, `String logLevel`, `String className`, `String message`, and optional `String stackTrace`.
- `MalformedLogEntry` represents a failed parsing attempt, preserving original log content and the reason for failure.
- `LogParser` reads and parses individual files. `LogProcessingService` processes files and groups entries. `LogProcessingResult` holds both collections for the next processing stage.
- Every valid entry has a correlation ID. Under the initial synthetic log format, continuation lines represent stack traces, including the exception message.
- Java learning objectives: `InputStream`, `BufferedReader`, try-with-resources, `Pattern` and `Matcher`, `StringBuilder`, `Instant`, records, lists and maps. Keep the implementation simple.
- Out of scope: correlation ID-based grouping, chronological sorting, filtering and deduplication, AI integration, JSON serialization for AI analysis, general multiline messages and other log formats.

## History

<!-- Keep this updated. Earliest to latest -->

- Project setup and boilerplate cleanup
- File Upload API — Implemented multipart upload validation for one or two text files, standardized HTTP responses, and API acceptance tests.
