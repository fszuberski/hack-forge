# Evidence expiry checklist

The GET endpoint checks for identity and address evidence. Uploaded documents are already in PostgreSQL. The `on` parameter is a calendar date, not a server timestamp.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-checklist:test
./gradlew :interview-ai-boot-checklist:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i 'localhost:8080/applicants/demo/checklist?on=2026-12-01'
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
