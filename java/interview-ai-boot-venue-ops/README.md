# Venue Ops

A theatre runs a public box office and an operations desk. The building has general-admission guest zones as well as numbered seating. Hosts, cashiers and gate staff share this application. The same printed reference may exist in both ticketing systems.

The demo contains Friday and Saturday performances, separate section capacities, promotions, concession orders, admissions and occupancy reporting. Friday reservation R1 is a party of three.

## Set up during the prep hour

Use Java 17 and a running Docker engine. Import the extracted folder as a Gradle project. Testcontainers launches a disposable MySQL 8.4 database; Flyway applies the migrations and loads synthetic data. Each app launch starts fresh. External providers are simulated locally.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-venue-ops:test
./gradlew :interview-ai-boot-venue-ops:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v2/programme
curl -i localhost:8080/v1/reservations/R1
curl -i localhost:8080/v2/reservations/R1
curl -i 'localhost:8080/v2/programme/fri/quotes?section=floor&seats=3&voucher=FAMILY'
curl -i localhost:8080/ops/attendance/fri
curl -i localhost:8080/v2/reservations/R1/move -H 'Content-Type: application/json' -d '{"section":"floor","firstSeat":18}'
```

Stop with Ctrl-C. Before pairing, trace one example from HTTP to storage. Find two similarly named operations and explain whether they touch the same data. The passing suite checks selected customer journeys, not every business rule.

## Live AI-assisted session

Open the matching `INTERVIEW.md` in hack-forge when the interviewer gives you the ticket. Keep `SOLUTION.md` outside your assistant's workspace. Use `./gradlew interviewTest` in the extracted build for the initially failing examples. Both test tasks require Docker.

Try a read-only first prompt: “Trace this exact HTTP method and URL. Name the handler, the service it calls, the tables it writes and any other endpoints sharing that code. Cite file paths. Identify one tempting but unrelated path. Do not edit yet.” Check the answer against the mappings before giving the assistant a small change.
