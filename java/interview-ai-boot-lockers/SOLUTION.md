# Debrief: Station luggage lockers

**AI review:** The proposed key accepts the first collection and the second rental, but the second collection collides with the first COLLECTED row. A test stopping at successful re-rental misses the bug. Replaying collection on the first reference should leave the second ACTIVE until its own collection.

Replace deletion with a state transition on the rental identified by reference. Preserve the original customer and coordinates. Make the response mapping explicit. A unique key on `(station, locker_number, state)` allows just one historical COLLECTED row, which breaks the second collection.

```sql
ALTER TABLE locker_rental
  ADD COLUMN collected BOOLEAN NOT NULL DEFAULT FALSE,
  ADD COLUMN active_number INT GENERATED ALWAYS AS
    (IF(collected, NULL, locker_number)) STORED,
  ADD CONSTRAINT uq_active UNIQUE (station, active_number),
  DROP INDEX uq_allocation;
```

MySQL permits multiple NULLs in a unique key. Let the database enforce the active claim and map that specific conflict to 409. For a replay after re-rental, never look up the row to collect by coordinates alone.

**Follow-up:** Rent as `Mary Jane` and inspect the response and saved name. Only `Mary` survives. File a separate data fidelity ticket with a multiword regression example.
