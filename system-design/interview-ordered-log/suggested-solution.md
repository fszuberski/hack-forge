# Debrief: order is assigned at append

[Open the drawing](suggested-solution.excalidraw). Promise a stable order of accepted appends **per customer**. Concurrent requests can land in either order. If A completes before B starts for that customer, B follows A. Store event time as metadata; sorting by a device clock can change a previously returned page.

## Partition the sequencer

Hash customer IDs into stable virtual partitions. Map each partition to a three-replica consensus group across failure domains. Its leader batches commands; acknowledge only after majority commit and application. Use a replicated state machine so the following changes are deterministic and recover together:

1. `append(customer, eventId, payload)` checks `(customer,eventId)` against a recent-ID index. Return the saved sequence for an identical retry; reject a changed payload.
2. For a new ID, increment the customer's head and append `(customer, sequence, eventId, payload, committedAt)` to the replay store. Commit the dedup entry with the append. Drive expiry from replicated timestamps or commands. Keep IDs beyond the 24-hour retry window; require a bounded request age or retain IDs longer if older retries must also be safe.
3. Snapshot heads and dedup state with the log position. Rebuild the replay index from retained segments on recovery. Retiring a segment must never reset a customer's head.

`GET /customers/{id}/events?after=40&limit=100` reads a committed prefix from an authorised stream. Pin a high-water sequence on page one. Seek by `(customer,sequence)` and return the exclusive resume cursor. Read the leader at a quorum-confirmed position or wait for a replica to reach the pinned position. Return `410` with the earliest retained sequence for an expired cursor and direct the caller to an archive if one exists.

## Replay the crash

The new leader recovers A and its ID mapping. B gets 42; retrying A returns **41**, leaving `[41:A, 42:B]`. An isolated old leader cannot commit a competing 42. A lagging follower catches up from segments or a snapshot before serving current reads. With no majority, reject writes.

A consumer crashing after applying A but before checkpointing may see A again. In a database sink, commit the effect and per-stream cursor together; accept only the next sequence. With an external sink, pass a stable effect ID and require deduplication there.

## Size the bottleneck

50 MB/s × 604,800 s ≈ **30.24 TB** of payload, or **90.72 TB** with three copies, before indexes, compaction space and headroom. If a benchmark allows 5 MB/s per leader, 20 evenly loaded partitions give 2× aggregate headroom. Check skew, quorum latency and disk growth.

**Interview tip:** the hot customer alone needs 15 MB/s. Moving it to a dedicated partition helps neighbours but cannot meet that rate on a 5 MB/s leader. Batch, provision a faster leader or throttle. Splitting by substream requires renegotiating the ordering promise.
