# Debrief: Cinema seats

**AI review:** Both transactions can read “absent” before either inserts. After dropping the index, both can then commit. The precheck is useful for feedback only. For `"03"` and `"3"`, expect one 201 and one 409 on the first show, another 201 on the second, and two stored rows overall.

The existing unique index is too broad. Add a replacement covering all three coordinates before removing the old one:

```sql
ALTER TABLE seat_booking
  ADD CONSTRAINT uq_show_seat UNIQUE (show_code, seat_row, seat_number),
  DROP INDEX uq_allocation;
```

Activate request validation and handle conversion errors separately. A database uniqueness violation may surface during flush or transaction completion. Translate only the named seat conflict to 409. Two workers need separate requests and bounded waits; verify one committed booking for the tuple.

**Follow-up:** GET by a prefix of a generated reference returns a booking. Reproduce with all but the final character on an otherwise empty database. Require exact-match lookup and a 404 for a truncated reference.
