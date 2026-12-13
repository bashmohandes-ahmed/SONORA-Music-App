# Test Strategy

## Java / Spring Boot
- `mvn clean verify` compiles and runs Spring Boot integration tests using MockMvc.
- Covered: application context, health endpoint, seeded catalog, event ingestion/analytics, missing-song 404, playlist creation.
- Future: validation edge cases, repository unit tests, Testcontainers/PostgreSQL, auth/authorization and API contract tests.

## C++
- CMake builds the C++17 library, CLI demo, and test executable.
- CTest covers empty queue, play/pause/resume/stop, next/previous, seek clamping, volume clamping, and queue clearing.

## Client
- Manual desktop/mobile viewport checks and live API smoke test are documented in README.
- Future: Playwright tests for search, playlist creation, queue transitions, accessibility and network failure behavior.

## Hadoop
- Maven packages Hadoop 3.4.1 dependencies and Local Mode configuration.
- Four supported aggregations: song counts/top songs, per-user counts, and event-type counts.
- JSONL fixture includes play and skip events.
- Local Mode execution must be run on a machine with JDK 17 and Maven; Windows native Hadoop operations may additionally require a compatible winutils binary.
