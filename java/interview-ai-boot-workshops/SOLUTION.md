# Debrief: Workshop enrolment

**AI review:** Waiting on the first future before submitting the second serializes the requests. `contains(201)` would also accept two successes or a success plus a server error. Submit both before waiting, coordinate their start, then assert exactly 201 and 409 in either order. The stored seat total must equal capacity minus one before and after the retry. Shut down the Java 17 executor in `finally`.

Lock the existing workshop row by primary key at the start of the write transaction, then read the current seat total for that workshop. Keep capacity validation and insertion under that lock. The member key protects duplicates but cannot constrain sums across members. An alternative is a conditional counter update in the same transaction:

```sql
UPDATE workshop SET remaining = remaining - ?
WHERE code = ? AND remaining >= ?;
```

Backfill a new counter from existing seat totals. Distinguish a missing workshop from insufficient seats. A failed membership insert must roll back a successful decrement. Test a valid multi-seat enrolment followed by a duplicate and query availability outside the command.

**Follow-up:** The roster orders member codes descending. Demonstrate with two different codes on the same workshop and record the requested ascending order separately.
