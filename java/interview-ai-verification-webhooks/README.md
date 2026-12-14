# Did the applicant really go back to pending?

A verification provider sends **snapshots**, not increments. Each contains a partner ID, case ID, event ID, positive revision and status (`PENDING`, `CLEAR` or `REVIEW`). Delivery can repeat or arrive out of order. Revision gaps are legal. Work in memory with sequential deliveries; all inputs are non-null.

**60 minutes:** 10 to trace the legacy code and brief the assistant, 40 for the four tasks, 10 to demonstrate the mixed delivery trace and discuss durability. From `java/`: `./gradlew :interview-ai-verification-webhooks:test`.

1. **Reproduce the ticket (8 min).** Copy this legacy consumer into your test project. Pin the working case (a first delivery is visible) and reproduce the incident: `p1/C rev8 CLEAR`, then `p1/C rev6 PENDING` must still read `CLEAR`. Fix it. Unknown cases read as absent.

   ```java
   record Notice(String partner, String caseId, String eventId, long revision, String status) {}

   class Inbox {
       private final java.util.Map<String, Notice> latest = new java.util.HashMap<>();

       void receive(Notice notice) {
           latest.put(notice.caseId(), notice);
       }

       java.util.Optional<Notice> find(String caseId) {
           return java.util.Optional.ofNullable(latest.get(caseId));
       }
   }
   ```

2. **Isolate partners (8 min).** Change the lookup to require both partner and case ID. Deliver `p2/C rev1 REVIEW` after the incident: p2 sees `REVIEW`, p1 still sees `CLEAR`. Equal revisions with distinct IDs never replace the first accepted snapshot.
3. **Classify deliveries (14 min).** Return `APPLIED` for a new high revision and `STALE` for a first-seen event at an equal or lower revision. Event IDs are unique **within a partner**, across its cases. Remember even stale events: replaying identical content returns `DUPLICATE`; reusing the ID with different content returns `CONFLICT` and changes nothing.
4. **Notify on change (10 min).** Expose an ordered in-memory list of partner notifications. Emit one on the first snapshot or a status change, none for a higher revision with unchanged status (still advance the revision). A stale event, duplicate or conflict emits nothing. Assert the exact list after a mixed sequence.

**Work with AI:** Give it the legacy methods and the incident trace. Ask it to predict the final state before suggesting edits. After its patch, invent a two-partner trace it hasn't seen and run it. Discuss what would need one database transaction if delivery and notification survived a restart.

[Solution debrief](SOLUTION.md)
