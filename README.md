# SONORA — Music Streaming & Intelligence Platform

SONORA is an existing portfolio project extended as a multi-component engineering demo for Desktop and Mobile browsers. It combines a responsive PWA client, Spring Boot REST API, a C++17 playback-state core, and Hadoop MapReduce batch analytics.

> **Important scope statement:** the C++ component is a deterministic playback-state engine, not a production audio decoder/device output stack. The web player currently demonstrates playback state and progress in the browser; it does not stream licensed audio files. Catalog artwork and tracks are sample/demo data. Authentication, licensing, DRM, recommendations, and production deployment are not implemented.

## Repository layout

- `client/` — responsive HTML/CSS/JavaScript PWA (desktop + mobile).
- `backend/` — Java 17, Spring Boot 3.3.5, Spring Data JPA, H2 by default, PostgreSQL driver included.
- `cpp-engine/` — C++17 playback state library, CLI demo, CTest test executable.
- `analytics-hadoop/` — Hadoop 3.4.1 MapReduce jobs and JSONL fixture.
- `scripts/` — Windows PowerShell build/run/tool-check scripts.
- `agile/` — backlog, user stories, sprint plan.
- `docs/` — architecture and test strategy.

## Windows 11 prerequisites

1. **JDK 17** (not only a JRE). Set `JAVA_HOME` to the JDK directory and add `%JAVA_HOME%\bin` to `PATH`.
2. **Apache Maven 3.9+**. Add Maven's `bin` directory to `PATH`.
3. **CMake 3.20+**.
4. **C++17 compiler**: Visual Studio 2022 Build Tools (Desktop development with C++) or another supported compiler. For Visual Studio generator, run scripts from a Developer PowerShell/Developer Command Prompt.
5. **Hadoop 3.4.1 distribution only if you need Hadoop CLI/Windows-native integration.** Set `HADOOP_HOME` to its root and add `%HADOOP_HOME%\bin` to `PATH`. `winutils.exe` may be needed for some native Windows filesystem/permission operations; use a binary matching your Hadoop distribution. The packaged Java Local Mode job uses Maven-resolved Hadoop dependencies and does not bundle Hadoop.
6. A modern browser. Python 3 is optional for serving the static client.

No Maven or Hadoop distributions are copied into this repository.

## Quick start (PowerShell)

From the repository root:
```powershell
.\scripts\check-tools.ps1
.\scripts\build-backend.ps1
.\scripts\run-backend.ps1
```
API: `http://localhost:8080`. In a second terminal:
```powershell
cd client
py -m http.server 4173
```
Open `http://localhost:4173`. The UI falls back to a local sample catalog if the API is offline; when the API is online it loads songs/playlists and posts listening events.

## Backend

```powershell
cd backend
mvn clean verify
mvn spring-boot:run
```
Endpoints:
- `GET /api/health`
- `GET /api/songs` and `GET /api/songs?q=...`
- `GET /api/songs/{id}`
- `GET /api/playlists`
- `POST /api/playlists` body `{"name":"Focus"}`
- `POST /api/playlists/{id}/songs/{songId}`
- `POST /api/events/listen` body `{"songId":"s1","userId":"listener-1","durationSeconds":90,"eventType":"play"}`
- `GET /api/analytics/summary` (total events, unique listeners, top songs, per-user and per-event counts)

H2 console: `http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:mem:sonora`, username `sa`, blank password. Data is in-memory and resets when the app stops. For PostgreSQL, set environment variables `SONORA_DB_URL`, `SONORA_DB_USER`, `SONORA_DB_PASSWORD`, then run with Spring profile `postgres`; configure schema migrations before using `ddl-auto=validate` in production.

## Hadoop analytics

```powershell
.\scripts\build-hadoop.ps1
.\scripts\run-hadoop.ps1 -Mode song
.\scripts\run-hadoop.ps1 -Mode user -OutputPath output/users
.\scripts\run-hadoop.ps1 -Mode event -OutputPath output/events
```
Modes: `song` / `top` counts plays per song ID; `user` counts events per user; `event` counts event types such as `play` and `skip`. Input is one JSON object per line in `analytics-hadoop/input/listening-events.jsonl`. Output folders must not already exist. See `analytics-hadoop/README.md` for direct CLI details and Windows notes. Hadoop jobs run in Local Mode; this is not a multi-node cluster deployment.

## C++ playback engine

```powershell
cd cpp-engine
cmake -S . -B build
cmake --build build --config Release
ctest --test-dir build -C Release --output-on-failure
```
The core supports queue replacement/clear, play, pause, resume, stop, next, previous, bounded seek, and bounded volume. The demo is `sonora_demo`.

## Build everything

```powershell
.\scripts\build-all.ps1
```
This checks tool availability, verifies the Java backend, packages Hadoop analytics, builds the C++ core, and runs CTest. It does not start the web server or browser UI.

## API and client testing

Run backend integration tests with `cd backend; mvn clean verify`. Start the backend, then serve `client/` on port 4173 and inspect the API status indicator. For a quick API smoke test:
```powershell
Invoke-RestMethod http://localhost:8080/api/health
Invoke-RestMethod http://localhost:8080/api/songs
```
The browser uses `http://localhost:8080/api`; update `API_BASE` in `client/app.js` if your API is hosted elsewhere.

## Agile

See `agile/PRODUCT_BACKLOG.md`, `agile/USER_STORIES.md`, and `agile/SPRINT_PLAN.md`. These describe the intended incremental delivery and acceptance criteria.

## Known limitations / next engineering increments

- Real audio decoding/output, gapless playback, buffering, audio focus, and codec integration.
- Authentication, per-user ownership, authorization, rate limits, and secure secrets management.
- Persistent PostgreSQL schema migrations (Flyway), backups, and deployment configuration.
- More robust JSON schema validation and Hadoop integration tests against the packaged Local Mode JAR.
- Browser end-to-end automation (Playwright), accessibility audit, performance budgets, and CI.
- Production catalog ingestion with licensed audio and artwork; the included tracks are demonstration fixtures.
