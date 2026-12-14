# Workshop enrolment · AI-assisted pair coding

The community centre accepts a seat count per member. Workshop capacities are stored in `workshop`. The desk prints an alphabetical roster of member codes using `GET /v1/workshops/{code}/roster`.

## Before pairing

Open the extracted Gradle project with JDK 17. Start Docker; Testcontainers will provision a disposable MySQL 8.4 instance. Flyway applies `src/main/resources/db/migration` on startup, and Hibernate validates the schema.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Or, from hack-forge/java/
./gradlew :interview-ai-boot-workshops:test
./gradlew :interview-ai-boot-workshops:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v1/enrolments -H 'Content-Type: application/json' -d '{"name":"Ada","workshop":"ceramics","memberCode":"m7","seats":"2"}'
```

Expect 201 and a public reference on a fresh database. Trace the DTO through `EnrolmentController`, `EnrolmentService` and `EnrolmentRepository`. Compare the mocked service test with the committed MySQL read in the controller test. Stop with Ctrl-C; restarting resets the data.

## AI pairing setup

Open the extracted project as the assistant's workspace. When pairing starts, try this read-only prompt:

> Compare the mocked enrolment service test with the controller integration test. Identify what each establishes about stored seats, workshop capacity and distinct members. Cite assertions, not test names. No edits.

Compare its conclusions with the schema before sharing the first ticket. Keep `InterviewTest` and the repository's `INTERVIEW.md` for the live hour, and `SOLUTION.md` for afterward.
