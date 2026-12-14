# Debrief: three decisions per delivery

The old `put` implements “last arrival wins”. The contract needs three different questions: have we seen this event, is this snapshot newer, and did the visible status change? A single map keyed by case ID answers none of them reliably.

```java
record CaseKey(String partner, String caseId) {}
record EventKey(String partner, String eventId) {}
```

In the sequential consumer, look up the event key first. With an immutable `Notice` record, equality covers the whole payload. Return duplicate or conflict for an existing key; otherwise remember the notice even if it is stale. Compare revisions only within the case key. Install a strictly newer snapshot; append its notification only if the previous snapshot was absent or its status differed.

**Trace to check:** `e1/8/CLEAR`, `e2/6/PENDING`, `e2/6/PENDING`, `e3/10/CLEAR`, `e4/9/REVIEW` on one case yields `APPLIED, STALE, DUPLICATE, APPLIED, STALE`, one notification, final revision 10. Changing e2's case while keeping the same partner must conflict. Using e2 under another partner is independent.

A durable version can insert a unique partner/event record, conditionally advance the case and insert a notification into an outbox in one transaction. Publishing from that outbox may still repeat delivery; downstream consumers need an idempotency key.
