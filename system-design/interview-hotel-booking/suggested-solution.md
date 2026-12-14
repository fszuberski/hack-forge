# Debrief: search is a hint, the supplier awards the room

[Open the drawing](suggested-solution.excalidraw). Start with the hotel's own website. No lock in our database excludes that buyer. Require the supplier to arbitrate inventory for the **whole stay**.

## Browse cheaply

`GET /offers` takes destination, local check-in and exclusive check-out dates, occupancy and currency. Cache by those fields plus rate class; share only public rates. Return an opaque offer ID binding hotel, room type, dates, occupancy, total including taxes, cancellation terms and validity. Refresh popular keys once per expiry. At 6,000/s a 95% hit rate leaves 300/s; at 90% it leaves 600/s. Coalesce misses, cap calls and shed cold queries if necessary. Measure miss rate by destination.

## Make the purchase explicit

`POST /bookings {offerId, acceptedTotal, currency}` with a customer-scoped key creates one `booking(id, guest, key, requestHash, offerSnapshot, holdId, holdUntil, supplierRef, phase, nextCheck)`. Reject key reuse with a changed request. Return `202` and expose the phase via owner-only `GET /bookings/{id}`.

1. Reserve €240 under the booking ID. Persist the next action with each phase change. A worker can resume after a crash by looking up the current operation.
2. Ask the supplier to book at €240 with the booking ID. On repricing or sold out, release the hold. Offer €260 only with fresh consent. On timeout, mark `BOOKING_UNKNOWN` and query by reference. Require supplier-side uniqueness for safe resubmission; otherwise investigate unresolved requests.
3. Once booked, capture the hold idempotently. Show `CONFIRMED` only with both the supplier confirmation and wallet capture. If capture times out, query the wallet before deciding to cancel.

## Walk the deadline

At minute 9, prioritise unresolved bookings as holds approach expiry. At minute 11, verify the hold expired **uncaptured**. Persist `CANCEL_PENDING`, request cancellation by supplier reference and confirm its outcome. Never charge a fresh amount automatically. If booked at minute 0 there are at most four free minutes left. Track that deadline independently of retries.

If cancellation cannot be confirmed, surface a pending case to the guest and page operations with both references and the bank's potential liability. Reconcile against supplier statements. A delayed “booked” response must not restart payment after cancellation starts.

**Interview tip:** name this an orchestrated saga and identify the compensation that can fail. A supplier inventory hold followed by commit would shrink the risk window, but requires a stronger partner API.
