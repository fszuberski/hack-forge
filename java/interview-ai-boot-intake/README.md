# Partner application intake

A partner submits a business and receives a numeric application ID. The GET endpoint scopes retrieval to that partner. The service currently inserts a row on every POST.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-intake:test
./gradlew :interview-ai-boot-intake:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/partners/demo/applications -H 'Content-Type: application/json' -d '{"reference":"r1","name":"Acme"}'
curl -i localhost:8080/partners/demo/applications/1
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
