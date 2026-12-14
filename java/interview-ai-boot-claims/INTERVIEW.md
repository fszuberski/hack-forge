# Live brief: Manual review assignment

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Protect assignments (10 min).** Reject missing or blank reviewer IDs with 400. Claiming an open unassigned review or repeating your own claim returns 200. A different owner means 409. Unknown IDs return 404.
2. **Release (10 min).** Add `POST /reviews/{id}/release` with the same body. Only the current owner can release an open review. Return 200 with null owner or 409 if ineligible.
3. **Close (12 min).** Add `POST /reviews/{id}/close` for the current owner. Preserve the reviewer, mark closed, return 200. Any subsequent mutation, even by that owner, returns 409. Apply the same input and existence checks to all commands.
4. **Race (18 min).** Race two different reviewers for one unassigned case. Assert one 200, one 409 and a GET matching the winner. Use independent requests and bounded waits. Explain how your change works with two app replicas.

Ask AI to propose a race test. Review whether both requests are in flight before either result is awaited and whether worker exceptions reach JUnit.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-claims:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
