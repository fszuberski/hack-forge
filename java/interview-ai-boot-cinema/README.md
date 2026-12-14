# Cinema seats · AI-assisted pair coding

Each screening uses a rectangular auditorium. Customers book a numbered seat with POST and retrieve their confirmation at `GET /v1/bookings/{reference}`.

## Before pairing

Open the extracted Gradle project with JDK 17. Start Docker; Testcontainers will provision a disposable MySQL 8.4 instance. Flyway applies `src/main/resources/db/migration` on startup, and Hibernate validates the schema.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Or, from hack-forge/java/
./gradlew :interview-ai-boot-cinema:test
./gradlew :interview-ai-boot-cinema:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v1/bookings -H 'Content-Type: application/json' -d '{"name":"Ada","showCode":"matinee","seatRow":"3","seatNumber":"8"}'
```

Expect 201 and a public reference on a fresh database. Trace the DTO through `SeatBookingController`, `SeatBookingService` and `SeatBookingRepository`. Compare the mocked service test with the committed MySQL read in the controller test. Stop with Ctrl-C; restarting resets the data.

## AI pairing setup

Open the extracted project as the assistant's workspace. When pairing starts, try this read-only prompt:

> Trace one POST from `CreateRequest` to the stored seat. Cite the Java methods and deployed SQL constraints. Which guarantees come from Java and which from MySQL? Don't edit anything yet.

Check its claims against the source before sharing the first ticket. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live hour, and `SOLUTION.md` for afterward.
