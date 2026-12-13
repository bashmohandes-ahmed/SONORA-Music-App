# Execution Results — this delivery environment

The following checks were actually run against the modified source tree:

| Check | Result | Evidence / limitation |
|---|---|---|
| CMake configure (C++17) | PASS | GNU C++ 14.2 configured the project |
| C++ build | PASS | `sonora_core`, `sonora_tests`, and `sonora_demo` built |
| CTest | PASS | 1/1 test passed |
| C++ demo | PASS | Printed current track at 42s and next track |
| Frontend JavaScript syntax | PASS | `node --check client/app.js` completed without syntax errors |
| Maven POM / Hadoop XML parsing | PASS | Both POM files and both Hadoop XML files parsed as valid XML |
| JSONL fixture | PASS | All 7 sample records parsed as JSON |
| Backend Maven verify / Spring tests | NOT RUN | Maven executable is not installed in this execution environment |
| Hadoop Maven package / Local Mode jobs | NOT RUN | Maven and Hadoop CLI are not installed here |
| Live REST API / browser-to-API test | NOT RUN | Backend could not be started without Maven |

Runtime observed here: OpenJDK 21.0.12.1 (the projects target Java 17), GNU C++ 14.2, Node.js 22.16.0. The Java code and Hadoop jobs are configured for Java 17 but were not compiled or executed here. Run the provided PowerShell scripts on Windows 11 after installing/configuring JDK 17 and Maven to complete those checks.
