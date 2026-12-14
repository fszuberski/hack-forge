# Live pairing: Venue Ops

**60 minutes with an interviewer and a coding assistant.** Run `./gradlew interviewTest` in the extracted build or `./gradlew :interview-ai-boot-venue-ops:interviewTest` from `java/`. Treat the existing migrations as deployed.

## OPS-681 · A conflict at the desk cost a family its original seats

A Friday party tried to move from floor seats 3–5 to box seats 5–7. The desk saw HTTP 409, but the next lookup showed only one seat. The family still had its original confirmation. Operations wants to keep offering moves while this is fixed.

**0–8 min · Reproduce.** Start fresh and POST `{"section":"box","firstSeat":5}` to `/v2/reservations/R1/move`. Check the reservation and attendance report before and after. Ask AI to identify the write path and transaction boundaries. Explain to the interviewer which similarly named endpoint you excluded.

**8–22 min · Protect the group.** A successful move returns 200 with the existing response, consecutive seats in ascending order, on the same performance. Any conflict with another party returns 409. Leave every previous seat intact on failure and roll back unexpected write failures too. Moving to the same seats or overlapping your own seats must work.

**22–37 min · Apply the desk rules.** Require a nonblank section and positive first seat (400). Unknown reservation or unknown section for that performance: 404. Reject a cancelled or already admitted reservation with 409. A group extending past the last seat returns 400. Section codes are lowercase. Closed sales block new quotes only; the desk may still move an existing party. Assume no admission changes during a move.

**37–53 min · Competing desks.** Two confirmed, unscanned groups moving to the same free block must produce one success and one conflict, with the loser retaining its old seats. Race equal-sized groups on the same performance using independent committed fixtures. Verify both allocations, not just status codes.

**53–60 min · Review and demo.** An AI proposal checks availability, commits the release, then starts a new transaction for the inserts. Show a schedule where this fails. Demonstrate a case not given to the assistant, run both suites and explain one integration you deliberately left alone.

[Debrief after pairing](SOLUTION.md)
