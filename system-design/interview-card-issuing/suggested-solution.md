# Debrief: one order, one printing authority

[Open the drawing](suggested-solution.excalidraw). Ask whether the printer **atomically deduplicates** by reference and how long it remembers keys. A searchable reference alone cannot prevent two concurrent submissions.

## Accept locally

`POST /card-orders {cardRef, addressVersion}` takes an authenticated owner and an idempotency key. Verify ownership and eligibility, snapshot the encrypted delivery address, and commit these together:

- `orders(id, owner, key, requestHash, cardRef, addressSnapshot, printer, phase, trackingRef)` with unique `(owner,key)` and one live order per card reference.
- `jobs(orderId, action, nextAttempt, leaseUntil)` with unique `(orderId,action)` for outstanding work.

Return `202` with the order URL. A repeat resolves to the same order; a different payload under that key returns `409`. `GET /card-orders/{id}` checks ownership and reads local state. Keep address data out of queue messages and logs.

## Cross the boundary

A worker claims a due job in a short transaction, pins the printer and records `SUBMITTING` **before** calling it. Submit with the order ID as the printer key. A crash now means “possibly sent”. Query the same printer; retry only under its deduplication contract. A temporary lookup miss does not prove that the original request stopped running.

Store authenticated callbacks under unique `(printer,eventId)` and advance the order in the same transaction. Allow forward skips through `ACCEPTED → SHIPPED → DELIVERED`; retain a late `SHIPPED` for audit. Poll stale orders with jitter under the shared quota. Investigate conflicting terminal facts. Delivery alone never activates a card: require an authenticated owner, delivered order and proof of possession, then call the card service idempotently and reflect its result.

## Rehearse the outage

| Order | Evidence | Action |
|---|---|---|
| A | Still queued, no submission started | Atomically claim and pin printer B. |
| B | Printer A timed out | Show pending; reconcile with A. Do not send to B. |
| C | A guarantees cancellation before printing and rejects late submissions | Record the cancellation and start a new fulfilment attempt at B. |

At 40/s for 1,800 seconds, up to **72,000** jobs accumulate without rerouting. If 5 requests/s go to lookups and 40/s to new work, 5/s remain: **4 hours** to drain at one submission per job. Additional retries extend that. Alert on oldest unknown submission and quota saturation. Give support an attempt timeline and a reconciliation action rather than a second order button.

**Patterns to explain:** a transactional job table closes the commit-to-dispatch gap; a monotonic state machine tolerates reordering. Neither can make two independent printers deduplicate each other.
