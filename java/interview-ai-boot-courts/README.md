# Tennis court schedule · AI-assisted pair coding

Reserve a court for part of one day. Times are minutes since local midnight. The club has `clay` and `grass` courts. The desk also uses `GET /v1/courts/{court}/count` for the total number of reservations on that court.

## Before pairing

Open the extracted Gradle project with JDK 17. Start Docker; Testcontainers will provision a disposable MySQL 8.4 instance. Flyway applies `src/main/resources/db/migration` on startup, and Hibernate validates the schema.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Or, from hack-forge/java/
./gradlew :interview-ai-boot-courts:test
./gradlew :interview-ai-boot-courts:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v1/reservations -H 'Content-Type: application/json' -d '{"name":"Ada","court":"clay","playDate":"2027-06-01","startMinute":"540","endMinute":"600"}'
```

Expect 201 and a public reference on a fresh database. Trace the DTO through `CourtReservationController`, `CourtReservationService` and `CourtReservationRepository`. Compare the mocked service test with the committed MySQL read in the controller test. Stop with Ctrl-C; restarting resets the data.

## AI pairing setup

Open the extracted project as the assistant's workspace. When pairing starts, try this read-only prompt:

> Follow a reservation through the controller, service and migrations. Which time fields are parsed, which are validated and which participate in uniqueness? Point to the exact code. No edits.

Verify one assertion with a second request. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live hour, and `SOLUTION.md` for afterward.
