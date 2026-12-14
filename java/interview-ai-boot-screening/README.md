# Two-provider screening

The screening endpoint currently consults the identity provider. `DemoProvider` implements two vendor operations locally: `flag` yields a match, `offline` simulates an outage and other nonblank references return clear. No network access is needed.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-screening:test
./gradlew :interview-ai-boot-screening:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/applicants/demo/screen -H 'Content-Type: application/json' -d '{"identityRef":"ok","registryRef":"ok"}'
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
