# IncidentAnalyzer
AI powered application prototype that takes in logs from multiple services, intially just two, analyzes them explains the root cause and details the impact of the error. 

## Context Files

Read the following to get the full context of the project

- @context/project-overview.md
- @context/coding-standards.md
- @context/ai-interaction.md
- @context/current-feature.md

## Project Structure & Module Organization

- `src/main/java/com/example/practice/incident_analyzer/` contains the application code. `IncidentAnalyzerApplication.java` is the Spring Boot entry point. Keep new components under this base package so Spring can discover them.
- `src/main/resources/application.properties` holds application configuration. Use `static/` for static assets and `templates/` for view templates if needed.
- `src/test/java/` mirrors the production package structure and contains the application context test.
- `pom.xml` defines dependencies and build configuration. The Maven Wrapper configuration lives in `.mvn/wrapper/`.

## Build, Test, and Development Commands

Use JDK 21 and run the Maven Wrapper from the project root. On Windows, replace `./mvnw` with `mvnw.cmd`.

- `./mvnw spring-boot:run` starts the application locally.
- `./mvnw test` runs the test suite.
- `./mvnw clean verify` cleans and runs the Maven build and verification lifecycle.
- `./mvnw package` builds the application JAR in `target/`.


## Testing Guidelines

Use JUnit Jupiter for tests and Spring Boot testing support for application integration. Name test classes with the `Tests` suffix (for example, `IncidentAnalyzerApplicationTests`) and use descriptive method names. Add tests for new behavior and use the existing `@SpringBootTest` context test to verify application startup. No numerical coverage threshold is configured.

## Commit & Pull Request Guidelines

Git history is unavailable in this checkout. Use concise, imperative commit messages (for example, `Add incident analysis endpoint`). Keep changes focused. Describe the purpose and test results in pull requests, link relevant issues, and include screenshots for visible UI changes.

## Configuration

Keep credentials in environment variables or external configuration. Exclude generated build output and local IDE files using the existing `.gitignore`.
