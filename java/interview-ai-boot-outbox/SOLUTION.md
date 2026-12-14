# Debrief: Approval notifications

Claim the transition inside a transaction:

```sql
UPDATE applications SET approved = true WHERE id = ? AND NOT approved RETURNING id;
```

If a row changed, insert the outbox entry; otherwise check existence for replay versus 404. Uniqueness on `application_id` protects this single-transition model. The dispatcher reads the oldest unsent row, performs external I/O outside the approval transaction and marks it sent after acknowledgement.

If the process crashes after delivery but before the sent update, the next attempt uses the same event ID. The recipient must deduplicate for a single effect. A second worker would need a separate claim protocol. Do not mark the row sent before I/O just to suppress retries.
