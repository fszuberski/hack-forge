# AI-assisted pair coding: Tennis court schedule

**First 5 minutes:** Use the README prompt. Draw two adjacent bookings with your interviewer. Agree on the expected responses and have the assistant draft validation tests for TNS-18. Treat V1 and V2 as deployed.

**Next 50 minutes:** Work through the tickets in order. Decide on the interval semantics yourself before asking for a repository change.

1. **TNS-18 · Normalize invalid requests (12 min).** Accept ISO calendar dates and decimal minutes with `480 <= start < end <= 1200`. Both endpoints must be multiples of 30. A missing or malformed date/time, unknown court or blank name returns 400 with `{"message":"Invalid booking"}`.
2. **TNS-19 · Block overlaps (20 min).** For the same court and date reject any intersecting interval with 409. Adjacent reservations are valid. Cover equal starts, containment in both directions, a partial overlap and a second date.
3. **TNS-20 · Protect an empty schedule (18 min).** Two simultaneous requests with different starts but overlapping times must not both succeed. Show how to lock or reserve something that exists even before the first reservation. Demonstrate that two adjacent reservations can still commit.

### AI review during TNS-19 and TNS-20

An assistant proposes this filter after matching court and date:

```sql
AND (start_minute BETWEEN :start AND :end
     OR end_minute BETWEEN :start AND :end)
```

Trace it with an existing booking `[540,630)`. Independently calculate the expected responses for `[570,600)`, `[630,660)` and `[510,660)`. Ask AI to implement the query, then use your examples to review it.

**Independent check:** Ask the assistant to explain what two concurrent transactions would each read on an empty day. Verify the explanation against the actual lock or constraint in its patch. Add a test for bookings at the same time on different courts.

**Final 5 minutes:** Show a boundary test and explain how you addressed concurrent writes. Agree on a separate ticket for an unrelated defect.

Run `./gradlew interviewTest` in the ZIP or `./gradlew :interview-ai-boot-courts:interviewTest` from `java/`. The supplied examples start red. Add coverage for the remaining contract and run `test` too. [Debrief after the session](SOLUTION.md).
