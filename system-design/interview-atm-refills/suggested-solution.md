# Debrief: forecast notes and verify the refill

[Open the drawing](suggested-solution.excalidraw). An ATM can hold plenty of money and still be unable to serve a €10 request. Evaluate each cassette independently, then open a single visit for the machine.

## Estimate the load

For fresh data, estimate `atArrival = max(0, remaining − ceil(hourlyRate × hoursUntilArrival))`. Include the age of the reading in the horizon. For a visit, plan `max(0, 900 − atArrival)` notes, then use the actual count on site to avoid overfilling.

| Cassette | Now | Expected use | At arrival | Bring |
|---|---:|---:|---:|---:|
| €10 | 130 | 100 | 30 | 870 |
| €20 | 600 | 80 | 520 | 380 |

Tens trigger the job. Start with recent usage excluding refill jumps. Compare against same-hour historical demand and measure forecast errors before adding a more complex model. Rank jobs by predicted time to shortage minus travel time.

## Separate observations from assignments

`POST /readings {atm, epoch, seq, observedAt, counts}` goes to a durable stream partitioned by ATM. Use a bank-issued increasing boot epoch and a sequence within it. Store history keyed by `(atm,epoch,seq)`; only advance the latest projection for newer versions. A restart is a new epoch, never a guess based on packet arrival. Track observation age independently so replaying a backlog cannot make a silent ATM look healthy.

60,000/min means **1,000/s** normally, **6,000/s** for one snapshot each over ten seconds and 86.4M readings/day. Buffer bursts, prioritise a fresh snapshot on reconnect and roll up older history. Update latest counts, forecast and a job in one database transaction before acknowledging the stream. Periodically scan an index on freshness for missing machines.

## Make the job authoritative

Keep `visit(id, atm, phase, assignee, generation, dueAt, plannedCounts)` with a partial unique index on ATM for open phases. Repeated lows update the estimate. An outbox sends one notification per job generation; the app fetches the latest plan. `POST /visits/{id}/claim` conditionally changes `OPEN` to `ASSIGNED`. Only one update wins. Reassignment increments the generation; require a current assignment check before servicing and review uncertain visits before redispatch.

Completion enters `VERIFYING`. Require a fresh post-service reading tagged with the visit ID from the terminal and compare it to the recorded refill. Close only on agreement. A delayed pre-visit packet cannot confirm or reopen it. Ten minutes of silence raises a telemetry incident and flags the estimate as stale; keep any existing job visible.

**Interview tip:** ask how many machines ran out before a crew arrived. That and duplicate visits measure the outcome more directly than the number of alerts sent.
