# hack-forge

---
Personal project for learning different programming languages and concepts. 

## System design

[Design It: Revolut senior engineer practice](system-design/README.md) — 10 one-hour whiteboard drills with candidate reports, editable Excalidraw diagrams and solution notes. Start with [physical card orders](system-design/interview-card-issuing/README.md).

## Java

The [BVNK Spring Boot starters](#bvnk-spring-boot-interview-starters) use JDK 17 and Docker. The full Java build also requires a locally installed JDK 25.
Run `./java/gradlew -p java assemble` from the repository root.

- [Multithreading refresher](java/multithreading/README.md) — theory and 32 hands-on concurrency exercises.
- [Rate-limiter interview starter](java/interview-rate-limiter/README.md) — unfinished senior Java exercise with opt-in acceptance and test-repair tasks.
- [Rate limiter: one-hour live-coding drill](java/interview-multithreading-rate-limiter/README.md) — start from empty Java sources, enforce per-client quotas under concurrency, and practice low-level design questions.
- [Money-transfer interview starter](java/interview-money-transfer/README.md) — unsafe, unfinished PostgreSQL ledger exercise; Docker required for tests.

### Build It: 40-minute interview drills

Pick one brief, write a failing test for each new requirement, and open its `SOLUTION.md` after the timer. Each starter uses an in-memory store, Java 25, JUnit and Mockito; the exercises use Java 21-compatible APIs.

| Drill | What to practice |
|---|---|
| [Ticket office](java/interview-multithreading-ticket-office/README.md) | Sell the last tickets without overselling on a retry. |
| [Room booking](java/interview-multithreading-room-booking/README.md) | Move a reservation without losing it if the new dates are taken. |
| [Load balancer](java/interview-multithreading-load-balancer/README.md) | Select a backend while the registry changes. |
| [URL pool](java/interview-multithreading-url-pool/README.md) | Assign the last short code and preserve reverse lookup. |
| [Account ledger](java/interview-multithreading-account-ledger/README.md) | Transfer money atomically and deduplicate retries. |
| [TTL cache](java/interview-multithreading-ttl-cache/README.md) | Share an in-flight load without blocking callers. |
| [Event inbox](java/interview-multithreading-event-inbox/README.md) | Requeue a claim without letting a stale worker acknowledge it. |
| [FX quotes](java/interview-multithreading-fx-quotes/README.md) | Publish quotes in sequence and read consistent snapshots. |
| [Auction](java/interview-multithreading-auction/README.md) | Decide which bids count when the auction closes. |
| [Card holds](java/interview-multithreading-card-holds/README.md) | Reserve card funds and settle a capture racing a reversal. |
| [Payout batches](java/interview-multithreading-payout-batches/README.md) | Drain a FIFO batch while producers and other drainers are active. |
| [Merchant rankings](java/interview-multithreading-merchant-rankings/README.md) | Correct a purchase without exposing a partial leaderboard. |
| [Price alerts](java/interview-multithreading-price-alerts/README.md) | Fire one-shot threshold alerts while cancellation races a price tick. |
| [Statement feed](java/interview-multithreading-statement-feed/README.md) | Page through a stable statement while new entries arrive. |

### Revolut interview resources

- **Official guidance:** [How to ace your Java interview at Revolut](https://www.revolut.com/blog/post/how-to-ace-your-java-interview-at-revolut/) covers live coding, testing and multithreading.
- **Candidate reports — load balancer:** [incremental in-memory registry prompt](https://github.com/pulkitent/revolut-load-balancer#problem-statement) and [Java solution with random and round-robin selection](https://github.com/natalialopesmoreno/live-coding-revolut).
- **Candidate report — URL shortener:** [October 2025 timed, tests-first exercise](https://github.com/DivnychAndrii/url-shortener-interview-oct2025#readme), including a predefined pool of short URLs.
- **Money transfer:** [Glassdoor live-coding question](https://www.glassdoor.com/Interview/Live-coding-exercise-to-implement-money-transfer-between-accounts-focus-on-perfomance-and-concurrency-discussion-on-how-t-QTN_7387323.htm), [candidate's Java implementation](https://github.com/micael-vicente/revolut-live-coding/blob/HEAD/src/main/java/mv/revolut/live/transferapp/BalanceTransferService.java), and [older backend assignment with concurrency review feedback](https://github.com/peshrus/revolut-interview-backend-2019#review-result-with-my-comments).
- **Interview format:** [Glassdoor question on incremental requirements, concurrency, and TDD](https://www.glassdoor.com/Interview/Live-coding-exercise-with-focus-on-perfomance-and-concurrency-and-testing-bonus-for-using-tdd-Three-requirements-you-on-QTN_7387322.htm).
- **Community practice:** [load balancer, URL shortener, and ledger exercises](https://github.com/virtyaluk/revolut_coding) and [Java 25 ledger, token-bucket, and TTL-cache katas](https://github.com/tabmadi/revolut-interview-prep). These are preparation resources, not an official question pool.

### BVNK Spring Boot interview starters

Seventeen original, partially implemented apps for the [Senior Backend Engineer, Onboarding role](https://job-boards.eu.greenhouse.io/bvnk/jobs/5025994101). The invitation specifies a Spring Boot download **60 minutes before** the interview, Java 17, Gradle, Docker and pair programming. Exercises 1–10 use Spring JDBC and PostgreSQL for onboarding scenarios.

| Open before pairing | Open during pairing |
|---|---|
| 1. [Partner application intake](java/interview-ai-boot-intake/README.md) | [Live brief](java/interview-ai-boot-intake/INTERVIEW.md) |
| 2. [Verification provider callbacks](java/interview-ai-boot-callbacks/README.md) | [Live brief](java/interview-ai-boot-callbacks/INTERVIEW.md) |
| 3. [Evidence expiry checklist](java/interview-ai-boot-checklist/README.md) | [Live brief](java/interview-ai-boot-checklist/INTERVIEW.md) |
| 4. [Manual review assignment](java/interview-ai-boot-claims/README.md) | [Live brief](java/interview-ai-boot-claims/INTERVIEW.md) |
| 5. [Two-provider screening](java/interview-ai-boot-screening/README.md) | [Live brief](java/interview-ai-boot-screening/INTERVIEW.md) |
| 6. [Partner case search](java/interview-ai-boot-search/README.md) | [Live brief](java/interview-ai-boot-search/INTERVIEW.md) |
| 7. [Beneficial owner replacement](java/interview-ai-boot-owners/README.md) | [Live brief](java/interview-ai-boot-owners/INTERVIEW.md) |
| 8. [Onboarding invitations](java/interview-ai-boot-invites/README.md) | [Live brief](java/interview-ai-boot-invites/INTERVIEW.md) |
| 9. [Approval notifications](java/interview-ai-boot-outbox/README.md) | [Live brief](java/interview-ai-boot-outbox/INTERVIEW.md) |
| 10. [Embedded customer batch import](java/interview-ai-boot-imports/README.md) | [Live brief](java/interview-ai-boot-imports/INTERVIEW.md) |

**AI-assisted pair coding (11–15).** These five exercises borrow the booking-service structure and Jira-style workflow from a 2023 BVNK assessment. The tickets and AI review examples are original practice material. Each starter uses Spring Data JPA, Flyway and MySQL. Brief your assistant on one ticket, inspect its proposed change with the interviewer, then test a case you worked out independently.

| Open before pairing | AI suggestion to evaluate during the live hour |
|---|---|
| 11. [Cinema seats](java/interview-ai-boot-cinema/README.md) | [Can a pre-insert lookup prevent double bookings?](java/interview-ai-boot-cinema/INTERVIEW.md) |
| 12. [Station luggage lockers](java/interview-ai-boot-lockers/README.md) | [Will the proposed migration preserve repeat rentals?](java/interview-ai-boot-lockers/INTERVIEW.md) |
| 13. [Tennis court schedule](java/interview-ai-boot-courts/README.md) | [Does the generated overlap query cover every boundary?](java/interview-ai-boot-courts/INTERVIEW.md) |
| 14. [Workshop enrolment](java/interview-ai-boot-workshops/README.md) | [Does the generated race test actually prove the right outcome?](java/interview-ai-boot-workshops/INTERVIEW.md) |
| 15. [Ferry cabin reservations](java/interview-ai-boot-cabins/README.md) | [Where does the proposed group booking commit?](java/interview-ai-boot-cabins/INTERVIEW.md) |

**Larger AI-assisted sessions (16–17).** Each app has multiple business areas, overlapping API versions, a seeded MySQL database and a small live ticket. Start by tracing the exact request. Ask your assistant to justify which files it needs before letting it edit. Keep the live brief and solution outside its workspace.

| Open before pairing | Production Java files | Open during pairing |
|---|---:|---|
| 16. [Partner Hub](java/interview-ai-boot-partner-hub/README.md) | 36 | [HUB-324 · Application resubmission](java/interview-ai-boot-partner-hub/INTERVIEW.md) |
| 17. [Venue Ops](java/interview-ai-boot-venue-ops/README.md) | 35 | [OPS-681 · Group seat moves](java/interview-ai-boot-venue-ops/INTERVIEW.md) |

**Simulate the download.** From `java/` run `./gradlew starterZip` to create all seventeen archives, or select one:

```sh
./gradlew :interview-ai-boot-intake:starterZip
unzip interview-ai-boot-intake/build/distributions/interview-ai-boot-intake.zip -d ~/bvnk-intake-practice
```

Each ZIP includes a Gradle wrapper, sources, database schema, tests and a setup README. Extract into a fresh directory outside this repository. The live brief and solution stay here.

**Prep hour:** Set the IDE project and Gradle JVM to JDK 17, confirm `docker info` works, and check browser screen sharing. Run `./gradlew test` and `./gradlew bootRun` in the extracted app. Testcontainers starts PostgreSQL 17 or MySQL 8.4 automatically. Try the README's curl example, trace one request and note questions for the interviewer. Use one app at a time on port 8080.

**Live hour:** Open the matching brief and run `./gradlew interviewTest`. These opt-in tests intentionally fail on unfinished requirements. Agree on the first example with your interviewer. Give the assistant the current ticket and relevant files, then review and test one change at a time. Run both test tasks before the demo. Explain one AI suggestion you accepted, changed or rejected and show the evidence. Read `SOLUTION.md` after the session.

### BVNK: live coding with AI

Fifteen original Java drills for the **60-minute AI-assisted round** for the [Senior Backend Engineer, Onboarding role](https://job-boards.eu.greenhouse.io/bvnk/jobs/5025994101). The team builds identity-check orchestration, partner APIs and webhooks for direct, embedded and nested customers. The duration comes from the candidate's round details; the scenarios, policies and division of time are practice material.

| Start here | Interview question |
|---|---|
| 1. [Verification webhooks](java/interview-ai-verification-webhooks/README.md) | A provider retries yesterday's decision. Can you fix the consumer without dropping today's? |
| 2. [Check planner](java/interview-ai-check-planner/README.md) | Which checks can run together, and can you spot an impossible plan before starting any? |
| 3. [Document prefill](java/interview-ai-document-prefill/README.md) | When should an extracted field fill a form, and what happens after a customer edits it? |
| 4. [Review decisions](java/interview-ai-review-decisions/README.md) | What exactly did the reviewer approve if new evidence arrived while the screen was open? |
| 5. [Provider reconciliation](java/interview-ai-provider-reconciliation/README.md) | A webhook went missing. Which cases disagree with the provider at the reporting cutoff? |
| 6. [Partner permissions](java/interview-ai-partner-permissions/README.md) | Can a nested partner onboard a customer when its parent no longer permits it? |
| 7. [Screening retries](java/interview-ai-screening-retries/README.md) | A provider says “try again later”. When is the next attempt due, and when do you stop? |
| 8. [Agreement signing](java/interview-ai-agreement-signing/README.md) | Which signatures still count after the terms change? |
| 9. [CRM sync](java/interview-ai-crm-sync/README.md) | Salesforce accepted a record, but the client timed out. Where should the next sync resume? |
| 10. [Screening evaluation](java/interview-ai-screening-evaluation/README.md) | A proposed policy sends fewer cases to review. Which mistakes would that improvement hide? |
| 11. [Ownership trace](java/interview-ai-ownership-trace/README.md) | How much of a business does one person own through several holding companies? |
| 12. [Review clock](java/interview-ai-review-clock/README.md) | Did a case breach its deadline after accounting for overlapping pauses? |
| 13. [Case dispatch](java/interview-ai-case-dispatch/README.md) | Can a small partner get a turn when another submits a thousand cases? |
| 14. [Evidence matching](java/interview-ai-evidence-matching/README.md) | Can the available documents cover every check without counting a document twice? |
| 15. [Provider invoice](java/interview-ai-provider-invoice/README.md) | Does a volume discount apply to the whole invoice or only to checks above the threshold? |

**How to rehearse:** Give your coding assistant the current task and synthetic examples; keep `SOLUTION.md` out of its context until the timer ends. Ask for a plan or counterexample before a patch. Predict the result of one case yourself, run it, and explain which suggestion you accepted or changed. Each module has a Gradle command, four tasks and a separate Java debrief. The only starter test checks JUnit/Mockito; you write the behavior tests. No model API or vendor account is needed.

**What informed the format:**

- [BVNK's AI engineering article](https://www.bvnk.com/blog/how-we-scaled-enterprise-ai-at-bvnk) describes focused context and spec-first coding with agents. Its onboarding examples pair document extraction with deterministic checks, human approval for high-stakes actions and auditable decisions.
- [Meta Careers](https://www.metacareers.com/hiring-process) describes an integrated interview assistant and recommends practicing reading, debugging and extending code. [Hello Interview's account of Meta rounds](https://www.hellointerview.com/blog/meta-ai-enabled-coding) describes progressively fixing, implementing and improving one problem; that's the model for the webhook exercise.
- [Business Insider's reporting on Google's pilot](https://www.businessinsider.com/google-job-interview-software-engineers-ai-assistant-coding-2026-5) describes reading, debugging and optimizing existing code with an approved assistant, including validating its output. The reconciliation drill gives you a small oracle against which to check an optimization.
- [Microsoft's technical interview guide](https://careers.microsoft.com/v2/global/en/hiring-tips/technical-interviewing.html) emphasizes clarifying ambiguities, making a plan, running the code and testing boundary conditions. This is general interview guidance, not a claim about AI access at Microsoft or BVNK.

## Kotlin

Both modules use stable Kotlin 2.4.21 (language/API 2.4), JDK 25, and JVM 25 bytecode.
With `JAVA_HOME` pointing to JDK 25, run `./kotlin/gradlew -p kotlin build`.

## Rust

- [UUID CLI](rust/uuid/README.md) — generate v4 or v7 UUIDs with an optional count.
