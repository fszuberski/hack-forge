# Embedded customer batch import

Partners upload a JSON array of synthetic customer references and country codes. The API returns one result per input position, starting at index zero. Each insert currently commits separately.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-imports:test
./gradlew :interview-ai-boot-imports:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/partners/demo/imports -H 'Content-Type: application/json' -d '[{"reference":"r1","country":"GB"},{"reference":"r2","country":"DE"}]'
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
