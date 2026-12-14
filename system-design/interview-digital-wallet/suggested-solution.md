# Debrief: make one commit explain both balances

[Open the drawing](suggested-solution.excalidraw). Start with a single regional relational writer and synchronous durable failover. Both accounts live inside one transaction boundary. A successful response means the money is already spendable.

## Contract and records

`POST /transfers {to, cents, currency}` derives the sender from the authenticated wallet. Require positive bounded integer cents, EUR and distinct open accounts. Use these records:

| Record | Purpose |
|---|---|
| `transfer(id, sender, key, requestHash, outcome)` | Unique `(sender,key)`; return the saved outcome or `409` on a changed payload. |
| `account(id, balance, version)` | Current funds with a nonnegative constraint; version orders this account's postings. |
| `posting(account, version, transfer, delta)` | Primary key `(account,version)`; unique `(transfer,account)`. Immutable signed entries. |
| `outbox(eventId, transfer, payload, sentAt)` | Durable notification intent committed with the transfer. |

## Draw the transaction

1. Insert the request key. On conflict wait for the winner, then compare the request and return its result. Rollback permits a fresh attempt.
2. Lock both accounts by ascending ID, even for the opposite direction. Recheck status and funds under the locks. Persist an insufficient-funds outcome without postings so retries of L are stable.
3. In one posting routine write `−7000` and `+7000`, advance both versions and balances, record success and enqueue the event. Restrict direct table writes. Commit before responding. Retry aborted transactions under the same key.

With no intervening credit, a K win leaves Ana with €30, the recipient up €70 and L declined. A concurrent incoming payment changes the calculation only if ordered before the relevant check. Replaying K creates zero new postings. An outbox relay may publish twice after a crash; deduplicate the notification by event ID. Check that postings sum to zero per transfer and that balances match opening funds plus postings.

## Read and scale

`GET /balance` reads the writer for spending decisions. `GET /postings?before=version` seeks backwards on the primary key; fix an upper version on the first page. A replica serving history must reach the requested version or fall back to the writer. Two postings × 5M × 365 × 200 B ≈ **730 GB/year** before indexes and replicas.

The hot account sees 800 credits/s: a serialized update has only **1.25 ms** per credit on average before queues grow. Measure lock wait and commit latency. Read replicas help the 20k reads/s, not this row. If needed, batch credits with a bounded delay, acknowledging the batch only after commit. Discuss the latency and larger lock set before proposing cross-shard transfers.
