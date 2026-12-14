# Live brief: Partner case search

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Define order (10 min).** Sort by submitted time descending, then ID descending. Limit defaults to 20; outside 1–100 returns 400. Preserve the `items` envelope.
2. **Filter (10 min).** Add optional `state` (CLEAR or PENDING; other values return 400). Filter within the requested partner before limiting.
3. **Continue (18 min).** Accept optional `after=seconds:id` as an exclusive position, even if the row no longer exists. Require exactly two positive decimal longs separated by a colon, otherwise 400. Return `next` using the last emitted row only if another matching row exists, otherwise null.
4. **Verify under inserts (12 min).** Fetch page one, insert a newer case, then resume with the same filters. No repeated or skipped original rows. Include a tie spanning pages and an exactly full last page. Explain an index and the limitations when states change.

Ask AI for a SQL predicate and test it using equal timestamps. Check whether each branch of the predicate preserves the partner filter.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-search:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
