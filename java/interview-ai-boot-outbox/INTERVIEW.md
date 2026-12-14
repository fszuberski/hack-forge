# Live brief: Approval notifications

**60 minutes with your interviewer.** Use the first 5 minutes to clarify the contract and the last 5 to demonstrate your changes. The four tasks below take 50 minutes. Agree on a small failing example before asking AI for edits.

1. **Decouple (12 min).** Keep 404 for unknown applications. Replace the direct notification with one unsent outbox row in the same transaction as the approval. Return 204 without calling the partner. Prove a failed enqueue rolls back approval.
2. **Deduplicate (10 min).** Repeated and concurrent approvals return 204 but produce one event in total for that application, even after delivery.
3. **Dispatch (15 min).** Add `POST /outbox/dispatch` for a single sequential worker. Send at most the oldest unsent event by event ID. Pass that stable ID and application ID to the adapter. Mark sent only after acknowledgement. Return 200 with `{"sent":true}` on delivery or `{"sent":false}` when empty.
4. **Recover (13 min).** A partner timeout returns 503 and leaves the same event pending for the next call. Use a fake that records the effect then times out once. Demonstrate two attempts with one key and one recipient effect. No scheduler required.

Ask AI whether the database transaction alone guarantees exactly one partner effect. Draw the point where a crash can still cause redelivery.

Run `./gradlew interviewTest` in the extracted project or `./gradlew :interview-ai-boot-outbox:interviewTest` from `java/`. These acceptance examples start red and cover only part of the brief. Add the missing cases and rerun `test` as well. After pairing, see [solution notes](SOLUTION.md).
