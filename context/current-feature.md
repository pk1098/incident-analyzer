# Current Feature: Log Preprocessing

## Status

<!-- Not Started|In Progress|Completed -->

In Progress

## Goals

- Consume all successfully parsed log entries from Feature 02, grouped by service in `Map<String, List<LogEntry>>`, and exclude malformed entries.
- Flatten the service-specific collections and group all valid log entries across services by `correlationId`.
- Retain only correlation groups containing at least one `ERROR` entry, preserving every entry in each qualifying group regardless of log level.
- After filtering, sort each retained group independently by timestamp in ascending order and preserve all log fields, including stack traces.
- Return the preprocessed logs as `Map<String, List<LogEntry>>`, keyed by correlation ID.
- Return an empty collection for empty input or when no correlation groups qualify. The calling component should return `No errors to analyze` and skip AI analysis in this scenario.
- Add acceptance tests covering cross-service grouping, separate correlation IDs, unordered timestamps, INFO/WARN-only group exclusion, mixed INFO/ERROR group retention, stack trace preservation, no qualifying groups, and empty input.

## Notes

- Spec: [Feature 03 — Log Preprocessing](feature/03-log-preprocessing.md).
- Build on Feature 02's structured log processing result and keep the preprocessing component focused on Java collections.
- Learning objectives: Stream API, `flatMap()`, `Collectors.groupingBy()`, `filter()`, `anyMatch()`, `Comparator`, `sorted()`, and method references.
- Keep the implementation simple and focused on Java fundamentals.
- Out of scope: log deduplication, stack trace compression, token optimization, AI integration, JSON serialization, and historical incident analysis. Transform the map into the illustrated JSON structure when preparing the AI request in a later feature.

## History

<!-- Keep this updated. Earliest to latest -->

- Project setup and boilerplate cleanup
- File Upload API — Implemented multipart upload validation for one or two text files, standardized HTTP responses, and API acceptance tests.
- Log Processing — Implemented line-by-line log parsing, multiline stack traces, malformed entry collection, service-based grouping, upload integration, and acceptance tests.
