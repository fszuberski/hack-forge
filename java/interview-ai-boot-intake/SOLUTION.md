# Debrief: Partner application intake

An HTTP retry needs durable identity scoped to `(partner, reference)`. Normalize and validate before using either field. Add a unique constraint on that pair and attempt the insert first:

```sql
INSERT INTO applications(partner, reference, name) VALUES (?, ?, ?)
ON CONFLICT (partner, reference) DO NOTHING RETURNING *;
```

Return 201 for an inserted row. Otherwise issue a **new statement** at PostgreSQL READ COMMITTED to read the winner and compare the normalized name for 200 or 409. A single statement combining insert and fallback SELECT can miss a concurrent winner due to its snapshot. Return the original stored ID. Keep the existing partner predicate on GET.

Submit both workers before waiting, propagate failures and assert both statuses, matching IDs and one committed row. A process-local lock cannot cover a second replica.
