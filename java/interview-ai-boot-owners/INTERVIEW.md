# Live brief: Beneficial owner replacement

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Identify the company (8 min).** GET and PUT on an unknown company return 404. An existing company may currently have no owners. Preserve person ordering.
2. **Validate (12 min).** PUT requires a nonempty array of non-null owners, distinct nonblank case-sensitive person IDs and positive shares totaling at most 10,000. Reject violations with 400 without changing the prior statement. Partial ownership is valid.
3. **Commit once (15 min).** Guarantee full rollback on an unexpected insert failure, including restoring deleted rows. Prove it with a database constraint or a controlled write failure after at least one successful insert.
4. **Serialize replacements (15 min).** Two concurrent valid PUTs must each return their own complete statement. The final set must be one submitted list, never a mixture. Consider an initially empty company.

Ask AI to mark where the transaction starts and ends, including the response read. Can a lock on the current owners protect an empty company?

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-owners:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
