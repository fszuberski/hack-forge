# hack-forge

---
Personal project for learning different programming languages and concepts. 

## Java

Requires a locally installed JDK 25.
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
