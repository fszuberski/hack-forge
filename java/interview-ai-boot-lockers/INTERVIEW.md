# AI-assisted pair coding: Station luggage lockers

**First 5 minutes:** Use the README prompt and confirm the current receipt lifecycle with your interviewer. Ask the assistant to turn LUG-71 into a reproducible HTTP test. Treat V1 and V2 as deployed.

**Next 50 minutes:** Share one ticket at a time. Request the migration plan before accepting Java changes.

1. **LUG-71 · Define collection (10 min).** A first collection returns 204. Unknown references return 404. Today the receipt vanishes: reproduce this with two requests.
2. **LUG-72 · Keep receipts (20 min).** Preserve every rental. Include `state` (ACTIVE or COLLECTED) on create and lookup. Collecting twice returns 204 without changing history. Existing rows start ACTIVE. GET for an unknown reference remains 404.
3. **LUG-73 · Reuse the locker (20 min).** Only one active rental per station and locker number. A competing create returns 409. Rent, collect and rent the same locker three times, each time getting a new reference. Replaying a previous collection must leave the new rental active. Enforce exclusivity in MySQL.

Assume structurally valid create requests, with a customer name that should retain its original spelling and a lowercase station code.

### AI review during LUG-72 and LUG-73

An assistant proposes this V3 migration:

```sql
ALTER TABLE locker_rental
  ADD COLUMN state VARCHAR(12) NOT NULL DEFAULT 'ACTIVE',
  DROP INDEX uq_allocation,
  ADD UNIQUE KEY uq_history (station, locker_number, state);
```

Predict the rows after two complete rent–collect cycles at the same locker. Ask AI to compare its proposed uniqueness rule with the business rule. Require a migration that also works for a database with existing active rentals.

**Independent check:** Keep the first receipt, rent the locker again and replay the old collection while the second rental is active. Verify both references through GET, then collect the second rental.

**Final 5 minutes:** Demonstrate the history and explain the migration you accepted. Agree with your interviewer on a follow-up ticket for an unrelated defect.

Run `./gradlew interviewTest` in the ZIP or `./gradlew :interview-ai-boot-lockers:interviewTest` from `java/`. The supplied examples start red. Add coverage for the remaining contract and run `test` too. [Debrief after the session](SOLUTION.md).
