# Debrief: the map advertises; the inventory row decides

[Open the drawing](suggested-solution.excalidraw). Agree on a strict cutoff: the database must accept the authorisation **before** expiry. Starting checkout does not stop the clock. Explain this to the buyer before taking payment.

## Claim a group in one transaction

`POST /shows/{show}/holds {seats}` takes a buyer-scoped idempotency key and a sorted, distinct list of one to six seat IDs. Store `hold(id, buyer, key, requestHash, seats, total, expiresAt, phase)` and `seat(show, number, phase, holdId, expiresAt, version)` keyed by `(show,number)`. Keep all seats for a show together.

Lock requested rows in seat order, check every row exists, then sample the database wall clock **after** waiting for locks. Treat `HELD` with `expiresAt <= now` as free. A failed check changes no seats. On success write the same hold ID and `now + 5 min` to every row. Return the original deadline on replay. If Ana wins, Ben gets neither seat; A3 remains free.

## Decide payment versus expiry

`POST /holds/{id}/checkout` verifies the buyer and price and requests an authorisation keyed to the hold. On approval, lock the group's rows in the same order. Check ownership, phase, amount and time again. Use the same lock order across cleanup and checkout.

| Database decision | Outcome |
|---|---|
| 11:59:59.999 for a noon expiry, all rows still Ana's | Move the group to `CAPTURING` and insert a capture job together. Ben cannot reclaim A2. |
| Noon or later, or a seat has changed owner | Void Ana's authorisation. Ben can claim A2 and A3 if both are free. |
| Capture reply missing | Keep `CAPTURING`; query the provider by capture key. Ordinary expiry cannot release these seats. |

Serialize callbacks by payment attempt. A duplicate approval for an already accepted payment returns its existing result, never a void. On confirmed capture, mark `SOLD` and issue unique tickets in one transaction. Release only on definitive failure, guarded by the matching hold ID. Reconcile overdue attempts and alert on seats stuck in capture.

## Keep the hot show usable

Serve a cached map and versioned deltas rather than sending 10,000 full reads/s to the writer. On a stream gap refresh the map. Show expiry locally as an estimate. A sweeper clears only still-expired rows for the expected owner; lazy expiry on the write path preserves availability while it lags.

**Interview tip:** sharding by show does little for one launch. At 5,000 requests/s, up to 30,000 row checks/s concentrate on a few desirable sections. Use admission tokens and a waiting room sized from measured lock waits. Reject excess traffic before it consumes database connections.
