# Debrief: approval reserves funds; delivery determines the debit

[Open the drawing](suggested-solution.excalidraw). Ask what evidence the device can recover after a power loss. The bank cannot infer physical delivery from a successful authorisation or a silent terminal.

## Authorise once

The terminal persists a withdrawal ID before sending `authorise(terminal, withdrawalId, accountRef, cents)`. Bind the ID to the request contents and reuse it across restarts. The gateway authenticates the message, rejects changed repeats and returns the original decision with its original dispense deadline. An old approval cannot extend that deadline.

In the ledger transaction, create `withdrawal(id, terminal, amount, phase, deadline, delivered)` and a matching hold. Serialize all channels on the same account. If the €80 hold wins, €20 remains available and the €40 purchase fails. If the card reserves first, decline the withdrawal. A balance enquiry distinguishes posted and available. Keep analytics outside the two-second path; if approval cannot be established in time, dispense nothing and report that fact.

## Tie the motor to a durable journal

Before actuation, consume the approval locally and journal `STARTED(id)`. Require the dispenser to remember operation IDs or refuse to repeat an uncertain command after restart. A duplicate approval must never start a second motor cycle. Report `complete(id, deliveredCents, journalRef)` from the persisted result until acknowledged.

| Trusted result for an €80 hold | Posted / available from €100 | Ledger transition |
|---|---|---|
| €80 delivered | €20 / €20 | Post €80 against ATM clearing and remove the hold. |
| €60 delivered | €40 / €40 | Post €60 and release the €20 remainder. |
| No notes delivered | €100 / €100 | Release the hold. |
| Unknown | €100 / €20 initially | Show pending and request evidence. |

Lock the withdrawal and account; apply the terminal result, balanced postings and hold removal in one commit. A matching repeat gets the same acknowledgement. Quarantine contradictory evidence, even after settlement.

## Handle the missing completion

At 15 minutes, request the device journal and reconcile dispenser counters, retracted notes and the network report. A timeout reversal is a request to investigate unless it proves no delivery. Give support an evidence trail and a review deadline. Agree a maximum hold duration; if policy mandates release before resolution, record the exposure in a case and handle later corrections as separate audited entries. Never silently revive the hold.

**Interview tip:** distinguish the two-second authorisation budget from the investigation deadline. Track approval latency, pending cash value by age and journal mismatches per terminal. At 800/s even 0.1% unknown outcomes sustained for 15 minutes mean 720 cases.
