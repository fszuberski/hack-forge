# Partner case search

The partner dashboard lists recent cases. `submitted_at` is an immutable positive epoch second and IDs are positive and unique within each partner. The demo includes ties and a different partner with an overlapping ID.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-search:test
./gradlew :interview-ai-boot-search:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i 'localhost:8080/partners/demo/cases?limit=2'
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
