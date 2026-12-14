# Station luggage lockers · AI-assisted pair coding

Passengers rent numbered lockers. The station desk uses `GET /v1/rentals/{reference}` for lookup and `POST /v1/rentals/{reference}/collect` when a passenger collects their luggage.

## Before pairing

Open the extracted Gradle project with JDK 17. Start Docker; Testcontainers will provision a disposable MySQL 8.4 instance. Flyway applies `src/main/resources/db/migration` on startup, and Hibernate validates the schema.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Or, from hack-forge/java/
./gradlew :interview-ai-boot-lockers:test
./gradlew :interview-ai-boot-lockers:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v1/rentals -H 'Content-Type: application/json' -d '{"name":"Ada","station":"north","lockerNumber":"4"}'
```

Expect 201 and a public reference on a fresh database. Trace the DTO through `LockerRentalController`, `LockerRentalService` and `LockerRentalRepository`. Compare the mocked service test with the committed MySQL read in the controller test. Stop with Ctrl-C; restarting resets the data.

## AI pairing setup

Open the extracted project as the assistant's workspace. When pairing starts, try this read-only prompt:

> Trace a rental through create, collect and lookup. For each request, predict the HTTP response and rows remaining in MySQL. Cite the methods that support your prediction. No edits.

Check its trace with curl before sharing the first ticket. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live hour, and `SOLUTION.md` for afterward.
