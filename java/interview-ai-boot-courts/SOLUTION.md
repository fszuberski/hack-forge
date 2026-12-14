# Debrief: Tennis court schedule

**AI review:** With `[540,630)` occupied, the three requests should yield 409, 201 and 409 respectively, each tested against the original fixture. The proposed query misses a request entirely inside the occupied interval and treats touching endpoints as a conflict because `BETWEEN` includes both bounds.

Two half-open intervals overlap if and only if `existing.start < requested.end && requested.start < existing.end`. Equality at either boundary permits adjacency. The V2 unique index catches identical starts only.

One option is to represent each occupied half hour in a child table with a unique key:

```sql
PRIMARY KEY (court, play_date, slot_start)
```

Backfill existing reservations before relying on that constraint. Insert all slots in increasing order and the booking in a single transaction. Alternatively create one permanent row per court, lock it before reading the day's schedule, and check overlap with a current read. This serializes different dates on one court but is simple for a two-court club. Do not rely on locking a query that finds no matching entity.

**Follow-up:** Book clay once and compare `/v1/courts/grass/count`. The dashboard uses the global count. File a scoped counting bug with data for both courts.
