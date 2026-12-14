# Debrief: Verification provider callbacks

Use a service transaction. Lock the case before classification (`SELECT ... FOR UPDATE`) and run the decision against the locked revision. Reject invalid payloads first. A stale snapshot is a successful no-op, not a missing case. Insert history and update only on advancement.

```sql
CREATE TABLE history (
    id text REFERENCES cases(id), revision bigint, verdict text NOT NULL,
    PRIMARY KEY (id, revision)
);
```

In a rollback test, preinsert a colliding history key for a unique case. Force an advancement, observe the constraint error, then query the current revision outside the failed transaction. A history key alone would not prevent an older revision overwriting a newer one.
