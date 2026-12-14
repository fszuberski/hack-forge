# Partner Hub

Partners manage embedded business applications. Direct customers still use an older submission API. The operations console also exposes registry comparisons, portfolio reports, partner contacts and review notes. Harbor and Orbit each have an `app-17`. Identifiers are local to the owning channel.

The demo has no login. Use the synthetic records only. Partner-facing and operations endpoints are separate client contracts.

## Set up during the prep hour

Use Java 17 and a running Docker engine. Import the extracted folder as a Gradle project. Testcontainers launches a disposable MySQL 8.4 database; Flyway applies the migrations and loads synthetic data. Each app launch starts fresh. External providers are simulated locally.

```sh
# Extracted project
./gradlew test
./gradlew bootRun

# Alternatively, from hack-forge/java/
./gradlew :interview-ai-boot-partner-hub:test
./gradlew :interview-ai-boot-partner-hub:bootRun
```

In another terminal:

```sh
curl -i localhost:8080/v2/partners/harbor/applications/app-17
curl -i localhost:8080/v2/partners/harbor/applications/app-17/evidence
curl -i localhost:8080/v1/applications/app-17
curl -i localhost:8080/ops/reports/harbor/portfolio
curl -i localhost:8080/v2/partners/harbor/applications/app-19/submit -H 'Content-Type: application/json' -d '{"expectedRevision":1}'
```

Stop with Ctrl-C. Before pairing, trace one example from HTTP to storage. Find two similarly named operations and explain whether they touch the same data. The passing suite checks selected customer journeys, not every business rule.

## Live AI-assisted session

Open the matching `INTERVIEW.md` in hack-forge when the interviewer gives you the ticket. Keep `SOLUTION.md` outside your assistant's workspace. Use `./gradlew interviewTest` in the extracted build for the initially failing examples. Both test tasks require Docker.

Try a read-only first prompt: “Trace this exact HTTP method and URL. Name the handler, the service it calls, the tables it writes and any other endpoints sharing that code. Cite file paths. Identify one tempting but unrelated path. Do not edit yet.” Check the answer against the mappings before giving the assistant a small change.
