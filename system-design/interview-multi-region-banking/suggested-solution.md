# Debrief: move the request to the account's writer

[Open the drawing](suggested-solution.excalidraw). A fresh remote read cannot reliably fit a 50 ms budget with a 90 ms minimum network round trip. Negotiate a fast **as-of** display and a slower authoritative approval path. Acknowledge the trade-off before drawing replicas.

## Partition by account, replicate by quorum

Map stable account buckets to shard groups. Place one voting data replica per region and prefer a leader near the account's home. Gateways cache the routing directory and follow newer terms on redirect. Each group uses a consensus protocol with durable majority commits. Record the request ID, payload fingerprint, decision, balance and account version together. No second writable copy exists during a partition.

- `POST /accounts/A/debits {operationId, cents}` routes to the leader. Verify access, compare available funds and apply the debit in one serialized command. Wait for a majority. A remote caller can pay a forwarding round trip **plus** a replication round trip; budget hundreds of milliseconds, then measure.
- `GET /accounts/A/balance?minVersion=18` can use a local replica if it has applied at least 18 and meets the display freshness bound. For example, require a recent replicated heartbeat within two seconds, with a clock-skew allowance. Otherwise fetch a current read through the leader or mark the display unavailable. An approval always uses authoritative state.

If A starts at €100/v17, a successful €30 debit returns €70/v18. Carry v18 in the session to Asia. A local v17 cannot satisfy it. Across devices without a shared token, offer a strong refresh or accept the agreed display lag. At an even split the local path serves roughly 40k reads/s per region.

## Cut the network

Restart the example at €100. Europe alone has one vote: it cannot acknowledge €80. The other two elect an up-to-date leader. If Europe's command had already committed to two replicas, the election preserves it and the new debit sees €20. Otherwise the majority can approve Asia's debit and discard divergent uncommitted entries on rejoin. A timeout is unknown; retry with the **original** operation ID. Never merge balances by latest timestamp.

Track quorum availability, commit latency, replica lag and stale display rates. Test by isolating the old leader after replication but before its response. The invariant is at most one successful €80 debit and a durable result for every acknowledged request.

## Cross a shard boundary

For asynchronous transfers, atomically debit A €40, credit source outbound clearing €40 and enqueue a transfer ID. The destination debits inbound clearing €40 and credits B €40 once under that ID. An acknowledgement marks the source transfer complete. Reconcile matching clearing entries by ID. Count a pending transfer once, not as spendable money at both ends.

An hour of downtime leaves `PENDING` and a replayable instruction. A lost acknowledgement permits redelivery, never a unilateral refund. Reversal needs definitive rejection with a durable barrier against future credit. If both balances must switch together, choose a distributed serializable transaction with replicated coordination and consistent reads; participants may wait through the outage.
