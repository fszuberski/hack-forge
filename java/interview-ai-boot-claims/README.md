# Manual review assignment

An operations dashboard shows an open, unassigned review called `demo`. Reviewers can already claim a case and read its owner. Reviewer IDs are synthetic; authentication is outside the exercise.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-claims:test
./gradlew :interview-ai-boot-claims:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/reviews/demo/claim -H 'Content-Type: application/json' -d '{"reviewer":"Ana"}'
curl -i localhost:8080/reviews/demo
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
