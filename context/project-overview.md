# AI Incident Analyzer

## Objective

Build a minimal AI-powered backend prototype for investigating incidents across two services. Start with a working end-to-end application, identify its limitations, and improve it incrementally.

This project is also an opportunity to practice API design, data modelling, Java development, software architecture and AI integration. The developer owns the design decisions; AI assists with design reviews and feature-by-feature implementation.

## Problem

Developers spend time manually investigating logs from multiple services to understand what went wrong, which services were affected and what might resolve the issue. Correlating events across services can make incident investigation time-consuming.

## Problem Statement

Develop an application that accepts logs from two services, correlates related events, and uses AI to identify potential root causes, summarize the incident and assess the observable impact on services.

The application should distinguish evidence from inference and should not claim a definitive root cause when the available logs are insufficient.

## Target Users

- Software developers
- QA and test engineers
- Production support engineers

## MVP Functional Requirements

- Users can upload two service log files in plain-text (.txt) format.
- The application identifies each service using its uploaded filename.
- The application analyzes and correlates log events across both services using correlation IDs.
- The application returns an analysis containing an incident summary, a potential root cause, impacted services, and relevant supporting log evidence when available.
- If the logs contain insufficient evidence, the application returns an inconclusive analysis instead of inventing a root cause.
- If processing or AI analysis fails, the application returns an appropriate error message.
- A minimal frontend allows users to submit logs and view the analysis.

## Input Assumptions

- The initial prototype accepts exactly two text files, one per service.
- The filename represents the service name.
- Relevant log entries include correlation IDs, timestamps and messages.
- Submitted logs are expected to cover related events or the incident being investigated.
- Development and testing use synthetic or appropriately sanitized logs.

## Analysis Outcomes

| Outcome | Description |
| --- | --- |
| Root cause identified | The analysis completes and identifies a potential root cause supported by the submitted logs. |
| Inconclusive | The analysis completes, but the available evidence is insufficient to identify a potential root cause. |
| Analysis failed | Log processing or the AI request fails, or the response cannot be interpreted. |

The exact response models and HTTP status codes will be decided during API design.

## High-Level Workflow

1. The user selects two service log files.
2. The frontend submits both files to the backend.
3. The backend validates and processes the logs.
4. The backend requests an AI-assisted analysis of the related events.
5. The backend returns the analysis or an appropriate error.
6. The frontend displays the result.

## Initial Technical Decisions

- Backend: Java and Spring Boot.
- Frontend: basic HTML, CSS and vanilla JavaScript.
- AI integration: OpenAI API. The Java integration approach will be evaluated during implementation.
- API: a single POST endpoint that accepts both log files.
- Processing: synchronous for the initial prototype.
- Persistence: no database for the initial prototype.
- Authentication: not required for the local-only prototype.

Detailed API contracts, data models and component architecture will be designed separately before implementation. Avoid adding infrastructure or abstractions without a demonstrated need.

## Basic Quality Requirements

- Handle missing or invalid input and processing failures gracefully.
- Ground AI conclusions in submitted logs and communicate uncertainty.
- Keep API credentials and confidential log information protected.
- Keep the initial implementation simple, readable and maintainable.

## MVP Success Criteria

- A developer can upload two valid service log files and receive an incident analysis.
- A synthetic incident with related correlation IDs produces a plausible, evidence-based diagnosis and identifies the observable impacted services.
- Logs with insufficient evidence produce an inconclusive result.
- Invalid input or AI processing failures produce understandable error responses.

## Development Approach

The developer will propose requirements, API contracts and data models before implementation. AI should review these drafts, identify gaps and explain trade-offs without taking over architectural decisions.

Implement one small feature at a time, review and test it, and then decide what to improve based on observed limitations. The goal is to learn through iterative development rather than to design a production-ready system upfront.
