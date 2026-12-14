# Onboarding invitations

An onboarding link is represented by a synthetic invitation ID. The POST endpoint records a claimant and returns a receipt. Times are UTC epoch seconds. A `Clock` bean is already wired.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-invites:test
./gradlew :interview-ai-boot-invites:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/invitations/demo/redeem -H 'Content-Type: application/json' -d '{"applicant":"A"}'
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
