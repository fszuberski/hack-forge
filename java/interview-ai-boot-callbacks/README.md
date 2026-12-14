# Verification provider callbacks

The provider sends full snapshots. Case `demo` starts pending at revision zero. Trace how a callback changes the GET response.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-callbacks:test
./gradlew :interview-ai-boot-callbacks:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/cases/demo/callbacks -H 'Content-Type: application/json' -d '{"revision":8,"verdict":"CLEAR"}'
curl -i localhost:8080/cases/demo
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
