# Approval notifications

The approval endpoint updates an application and calls a logging partner adapter synchronously. Inspect the unused `outbox` table. There is no broker or external partner account.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-outbox:test
./gradlew :interview-ai-boot-outbox:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i -X POST localhost:8080/applications/demo/approve
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
