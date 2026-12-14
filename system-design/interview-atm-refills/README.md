# Design It: which ATMs need a refill?

Build an operations service that predicts when an ATM will run short, tells a maintainer how many notes to bring and tracks the visit. Each machine reports remaining **note counts by denomination** once a minute. Messages can be duplicated, late or absent.

**60 minutes.** Assume 60,000 ATMs. Each cassette holds 1,000 notes. A crew needs four hours to arrive. For this exercise, request a refill when projected stock at arrival is at or below 50 notes for any denomination. Top up to 900 notes per cassette at the visit.

1. **Define the signal (8 min).** An ATM reports 130 tens and 600 twenties. It dispenses 25 tens and 20 twenties per hour. Is a visit due? Estimate the load by denomination.
2. **Ingest the fleet (12 min).** Design the report format, current inventory view and historical data. Every ATM reconnects within ten seconds of a network outage. A machine also restarts its sequence counter.
3. **Dispatch (20 min).** Two maintainers accept the same job. Low readings keep coming and a notification is redelivered. Show the authoritative assignment, reassignment policy and alert path.
4. **Verify the visit (20 min).** A worker says “done”. A low snapshot from before the visit arrives late. Another ATM has been silent for ten minutes. Prevent false reopenings and silent stockouts.

[Practice index and sources](../README.md) · After the timer: [diagram](suggested-solution.excalidraw) · [debrief](suggested-solution.md)
