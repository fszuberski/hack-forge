# Live brief: Two-provider screening

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Validate (8 min).** Both references must be nonblank. Reject invalid requests with 400 before invoking a provider or changing the last screening.
2. **Combine sources (12 min).** Call identity and registry once each. If either reports MATCH, return 200 REVIEW; only two clear results yield CLEAR. No automatic account approval.
3. **Degrade safely (15 min).** Translate `ScreeningProvider.Offline` independently for each source to UNAVAILABLE. Still check the other source. A match outranks an outage; otherwise any outage yields PENDING. Store the resulting outcome, replacing an earlier result. Unexpected failures must propagate without changing it.
4. **Explain (15 min).** Return and store `identity` and `registry` codes (CLEAR, MATCH, UNAVAILABLE) alongside `outcome`. Do not store or echo vendor references. Verify all nine result pairs and an earlier CLEAR followed by an outage.

Ask AI for the truth table, then test a first-provider outage followed by a second-provider match. Discuss whether wrapping both calls in one catch block changes the answer.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-screening:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
