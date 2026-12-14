# Live brief: Partner application intake

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Validate (8 min).** Strip surrounding whitespace from reference and name. Reject null or blank fields with 400 before writing. Both fields remain case-sensitive.
2. **Replay (14 min).** First use of a partner/reference returns 201. Resubmitting the same normalized name returns 200 with the entire original receipt, including its ID. Another partner may use the same reference.
3. **Conflict (12 min).** Reusing the reference with a different name returns 409. Confirm that GET and the row count still reflect the first submission.
4. **Race (16 min).** Two simultaneous identical submissions must yield one 201 and one 200, with one stored row. Write a bounded two-client test and explain why it also matters across service instances.

Ask AI to trace two concurrent requests through its proposed implementation. Identify what enforces uniqueness if both lookups return empty.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-intake:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
