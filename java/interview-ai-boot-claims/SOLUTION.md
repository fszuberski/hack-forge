# Debrief: Manual review assignment

The owner predicate belongs in the write or inside a transaction holding a row lock. For example:

```sql
UPDATE reviews SET reviewer = ?
WHERE id = ? AND NOT closed AND (reviewer IS NULL OR reviewer = ?)
RETURNING *;
```

Map no update to 404 for an absent ID, otherwise 409. Release and close both require `NOT closed AND reviewer = ?`. With no deletion, existence is stable. A read followed by an unconditional assignment still loses updates at READ COMMITTED.

Use two Java 17 executor workers, a timed barrier and timed future reads. Shut down the executor in `finally`. Avoid wrapping the test in a transaction: other connections must see the fixture.
