# Debrief: Partner case search

The cursor represents an ordering position, not an offset. PostgreSQL compares tuples lexicographically:

```sql
WHERE partner = ? AND state = ? AND (submitted_at, id) < (?, ?)
ORDER BY submitted_at DESC, id DESC LIMIT ?
```

Omit absent filters with fixed SQL fragments and bind all data. Fetch `limit + 1`; the extra row establishes that a next page exists but must not become the cursor. Consider `(partner, submitted_at DESC, id DESC)` and, if usage warrants it, another index with state after partner. Newer inserts fall above the cutoff. Without a snapshot this does not freeze changing membership or backdated inserts.
