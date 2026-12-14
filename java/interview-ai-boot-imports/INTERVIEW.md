# Live brief: Embedded customer batch import

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Bound the batch (8 min).** Accept 1–100 rows. An empty or oversized array returns 400 before any write. Preserve input order and zero-based indexes.
2. **Validate per row (12 min).** A null row, missing or blank reference, or country outside GB, DE, US returns INVALID at that position. Strip references, preserve case and compare countries exactly. Continue processing other rows with HTTP 200.
3. **Classify collisions (15 min).** Within a partner, first valid occurrence wins. An existing reference with identical country returns DUPLICATE; a different country returns CONFLICT. Neither changes persisted data. Apply the same rules within and across batches. Invalid rows never reserve a reference.
4. **Distinguish infrastructure failures (15 min).** Commit accepted rows together. An unexpected database error must roll back this entire upload, preserving earlier batches. Demonstrate with a forced failure on the second valid insert. Discuss reducing database round trips without changing the order of results.

Have AI suggest a bulk insert. Check its mapping of repeated references back to their original indexes, including the first invalid row.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-imports:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
