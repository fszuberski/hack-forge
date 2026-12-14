# Live brief: Verification provider callbacks

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Reproduce (10 min).** A provider delivers revision 8 CLEAR then 6 REFER. Older snapshots must return 200 with the current snapshot and leave GET unchanged. Unknown case: 404.
2. **Validate (10 min).** Require positive revision and one of PENDING, CLEAR, REFER, otherwise 400. Same revision and verdict is an exact replay (200); different verdict at the current revision is 409.
3. **Record changes (15 min).** Add a history table and `GET /cases/{id}/history` returning accepted snapshots by ascending revision. No initial pending row. Every strictly higher revision counts, including unchanged verdicts. Do not write history on stale delivery, conflict or replay.
4. **Protect the pair (15 min).** Update and history must commit together. Race revisions 9 and 10; the final snapshot is 10 and the history contains either just 10 or 9 then 10 for these arrivals. Demonstrate rollback if history insertion fails.

Ask AI for the shortest interleaving that breaks a separate read, comparison and unconditional update. Explain which part of your fix prevents it.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-callbacks:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
