# AI-assisted pair coding: Cinema seats

**First 5 minutes:** Agree with the interviewer on what makes two bookings compete. Use the README prompt to check the current constraints. Give your assistant CIN-201 first and request a failing HTTP test before a patch. Treat V1 and V2 as deployed.

**Next 50 minutes:** Work one ticket at a time. Review the diff before asking for the next change.

1. **CIN-201 · Reject invalid seats (12 min).** Validate nonblank name and show code (maximum 50 characters each), decimal row 1–12 and seat 1–20. Reject missing, malformed or out-of-range values with 400 before writing. `"03"` and `"3"` denote the same row.
2. **CIN-202 · Separate screenings (18 min).** A seat can be booked again for a different show. A second booking on the same show returns 409 and `{"message":"Seat already booked"}`. Keep the original confirmation readable. Show codes are lowercase slugs.
3. **CIN-203 · Close the race (20 min).** Ensure two simultaneous attempts at the same seat yield one 201 and one 409, even across instances. Prove it against MySQL and explain how you distinguish this conflict from another constraint failure.

### AI review during CIN-202 and CIN-203

An assistant suggests: “Drop `uq_allocation` in V3. In the transactional service, check `existsByShowCodeAndSeatRowAndSeatNumber` before saving. Return 409 when it returns true.”

Before asking AI to critique that plan, draw the database operations for two requests competing for an empty seat. Then ask it for the smallest patch that enforces the rule across instances. Inspect both the migration and exception handling.

**Independent check:** Race `"03"` against `"3"` on one show, then book that seat on a second show. Predict the status codes and committed row counts before running your test.

**Final 5 minutes:** Show the interviewer which guarantee you can demonstrate in MySQL. Explain one edit you made to the assistant's proposal and agree on a follow-up ticket for an unrelated defect.

Run `./gradlew interviewTest` in the ZIP or `./gradlew :interview-ai-boot-cinema:interviewTest` from `java/`. The supplied examples start red. Add coverage for the remaining contract and run `test` too. [Debrief after the session](SOLUTION.md).
