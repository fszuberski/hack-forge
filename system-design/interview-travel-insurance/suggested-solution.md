# Debrief: separate desired cover from confirmed cover

[Open the drawing](suggested-solution.excalidraw). Clarify “consecutive” first. Comparing only adjacent samples five minutes apart would **never** reach ten minutes. Agree to require an uninterrupted run of foreign observations spanning at least ten minutes, with no sampling gap over an agreed limit, say 15 minutes.

## Detect the trip in event time

`PUT /travel-preference {enabled, expectedVersion}` records consent, terms version and effective time. Ingest `(customer, observationId, observedAt, country)` from the trusted service. Ignore observations predating the current opt-in. Deduplicate and partition by customer. At 2M / 300 ≈ **6,667 samples/s**, stagger device schedules and monitor partition lag.

Hold samples until `observedAt + 2 min` using a timer and a trusted clock, then process in event-time order. Quarantine implausible timestamps. A home sample resets a candidate; a gap over 15 minutes restarts a candidate but does not silently terminate an active policy. Route events outside the lateness bound to correction review. Minimise stored data: discard raw observations after the correction window, keep decision times, country classifications and consent evidence with restricted access.

The 09:00 sample starts the run; 09:05 preserves it. BE at 09:10 qualifies at 09:12. A UK sample at 09:08 received at 09:09 would instead reset it. Without fresh evidence show detection unavailable. Assume no backdating: qualification alone buys no cover.

## Reconcile a policy per trip

Serialize trip creation and consent changes on the customer row. Keep `trip(id, customer, consentVersion, start, end, desired, insurerState, policyRef, effectiveFrom, effectiveTo)` and durable commands. Enforce one open trip per customer. On opt-out, immediately set desired cover off; do not wait for the location buffer.

| Desired | Observed insurer state | Action |
|---|---|---|
| On | None | Recheck consent, submit once under the trip ID. |
| Either | Submission uncertain | Look up that ID; avoid another purchase. |
| On | Active | Show the insurer's effective interval and policy reference. |
| Off | Active | Request termination under a stable end key and show cancellation pending. |

Record authenticated insurer events once by event ID. Use provider versions or fetch current state to handle reordering. Separate activation and termination keys; a late activation cannot change the customer's preference. Suppress stale “welcome” messages by checking the current trip before delivery.

**Walk the race:** opt-out cancels unsent work. If the request already escaped, reconcile until definitively rejected or ended. Home and opt-out converge on the same end command. Compare the insurer's billed interval to the consent timeline and flag disputed premiums for adjustment. Escalate aged unknowns and tell the customer coverage is unconfirmed. Track time from qualification to confirmed cover.
