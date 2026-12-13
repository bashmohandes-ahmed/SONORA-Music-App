# SONORA 1.1.0 — Change Log

## Preserved and enhanced
- Preserved the existing client, Spring Boot backend, C++ engine, Hadoop source, Agile artifacts, and documentation.
- Kept the current visual design and added navigation targets plus a visible queue list.

## Backend
- Maven coordinates updated to 1.1.0; Java 17 remains the compilation target.
- Added PostgreSQL JDBC runtime driver and environment-based datasource configuration.
- Added PostgreSQL profile properties while retaining H2 in-memory development defaults.
- Listening events now include eventType (defaults to play).
- Analytics summary distinguishes plays from all events and reports top songs, unique play listeners, plays by user, and event-type totals.
- Replaced the context-only test with MockMvc integration tests for health, catalog, event analytics, 404 handling, and playlist creation.

## Hadoop
- Upgraded Hadoop dependencies to 3.4.1 and Java release to 17.
- Added Local Mode configuration and a shaded executable JAR.
- Added `song`, `top`, `user`, and `event` aggregation modes.
- Song/user aggregations count `play` events; event aggregation counts event types such as play and skip.
- Added JUnit Local Mode integration tests and expanded JSONL sample data.

## C++
- Added resume and clearQueue operations.
- Hardened empty-queue and seek/volume boundary handling.
- Expanded deterministic tests for queue and playback state transitions.

## Developer experience
- Added six PowerShell scripts for checking tools, building/running the backend, building/running Hadoop, and building all components.
- Updated Windows 11 setup and run instructions, architecture/test strategy, Agile backlog, and execution-results report.
