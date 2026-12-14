# Beneficial owner replacement

The PUT endpoint replaces the current list of beneficial owners. One basis point is 0.01%. The starter has an existing company `demo` and performs separate delete and insert statements.

## Before the session

Use JDK 17 and a running Docker engine. Import the extracted project as a Gradle build. Testcontainers starts disposable PostgreSQL 17 automatically. Each test JVM and each app run gets a fresh database initialized from `src/main/resources/schema.sql`.

```sh
# Extracted starter
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-owners:test
./gradlew :interview-ai-boot-owners:bootRun
```

In another terminal, try this against the running app:

```sh
curl -i localhost:8080/companies/demo/owners
curl -i -X PUT localhost:8080/companies/demo/owners -H 'Content-Type: application/json' -d '[{"person":"Bo","basisPoints":7000}]'
```

Trace the request from the controller to the SQL and compare the result with `StarterTest`. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live session. Stop the app with Ctrl-C.
