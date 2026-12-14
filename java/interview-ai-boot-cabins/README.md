# Ferry cabin reservations · AI-assisted pair coding

A ferry has three decks with 20 numbered cabins each. Book one cabin per POST. `GET /v1/sailings/{sailing}/decks/{deck}/occupied` lists occupied cabin numbers in ascending order for one deck.

## Before pairing

Open the extracted Gradle project with JDK 17. Start Docker; Testcontainers will provision a disposable MySQL 8.4 instance. Flyway applies `src/main/resources/db/migration` on startup, and Hibernate validates the schema.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Or, from hack-forge/java/
./gradlew :interview-ai-boot-cabins:test
./gradlew :interview-ai-boot-cabins:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v1/cabins -H 'Content-Type: application/json' -d '{"name":"Ada","sailing":"morning","deck":"2","cabin":"7"}'
```

Expect 201 and a public reference on a fresh database. Trace the DTO through `CabinBookingController`, `CabinBookingService` and `CabinBookingRepository`. Compare the mocked service test with the committed MySQL read in the controller test. Stop with Ctrl-C; restarting resets the data.

## AI pairing setup

Open the extracted project as the assistant's workspace. When pairing starts, try this read-only prompt:

> Trace one successful and one duplicate cabin request. Identify the Spring transaction boundary, the database constraint and the HTTP exception mapping. Separate what the tests prove from your predictions. No edits.

Compare its trace with two calls to the existing endpoint. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live hour, and `SOLUTION.md` for afterward.
