# Architecture Decision Record — SONORA

## Components
- **Client:** responsive PWA, one codebase for desktop and mobile browser installation.
- **API:** Spring Boot REST service; controllers handle HTTP, services hold business rules, repositories persist data.
- **Persistence:** H2 in-memory for zero-setup local development. Production should use PostgreSQL and Flyway.
- **Playback core:** C++17 library models deterministic playback state and queue transitions. Audio codec/device output is intentionally outside this prototype.
- **Analytics:** Hadoop 3.4.1 MapReduce batch jobs aggregate events by song, user, and event type from JSONL files (Local Mode supported).

## Data flow
1. Client fetches catalog and playlists from REST API.
2. Playback interaction is handled in the client and can be mirrored by the C++ core demo.
3. Client posts a listening event after a track is played.
4. API stores the event and exposes an aggregate summary.
5. Exported JSONL events can be processed by Hadoop to produce song, user, and event-type counts.

## Key trade-offs
- PWA provides one installable UI for desktop and mobile, but does not equal native iOS/macOS applications.
- H2 reduces onboarding friction; it is not intended for production persistence.
- Hadoop is batch analytics, not a low-latency recommendation engine.
- The C++ state engine is testable without tying the project to a specific audio device API.

## Runtime boundaries
- The C++ engine models playback state; no codec or OS audio backend is linked.
- The browser player is a UI/demo transport and emits listening events; it does not fetch licensed audio.
- Hadoop is packaged as a shaded Maven artifact and uses local filesystem/LocalJobRunner settings for single-machine runs.
- PostgreSQL driver and environment-based configuration are provided; schema migrations and production hardening remain future work.
