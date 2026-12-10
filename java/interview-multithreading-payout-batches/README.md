# Build It: drain the next payout batch

A payout writer appends IDs to an in-memory queue. A dispatcher takes up to a requested number at once. IDs are unique inputs and batch sizes are positive. No network calls.

**40 minutes, tests first.** From `java/`: `./gradlew :interview-multithreading-payout-batches:test`.

1. **Queue (6 min).** Append A then B. Taking one returns A, then B, then empty. An empty queue never makes the caller wait.
2. **Batch (8 min).** Taking two from `[A,B,C]` returns `[A,B]` and leaves `[C]`. Taking five from `[C]` returns `[C]`. Previously returned batches must not change.
3. **Competing dispatchers (12 min).** With `[A,B,C,D]`, race two calls taking two each. One receives `[A,B]`, the other `[C,D]`, in either caller order. No interleaving such as `[A,C]` is legal.
4. **Publish a group (14 min).** Append several IDs as one operation, preserving group order. Starting with `[A]`, race appending `[B,C]` against taking three. The dispatcher gets either `[A]` with `[B,C]` remaining, or `[A,B,C]` with nothing remaining. It cannot get `[A,B]`.

The final queue must be thread-safe and non-blocking. Original Revolut-style practice. [Solution notes](SOLUTION.md).
