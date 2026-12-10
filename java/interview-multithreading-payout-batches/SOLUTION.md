# Debrief: where does one batch end?

A `ConcurrentLinkedQueue` makes individual polls safe. But if X polls A, Y polls B, and X polls C, then X has returned `[A,C]`. Nothing was lost, yet the batch contract was broken.

One small-queue implementation holds an immutable list in an `AtomicReference`. Taking a batch splits one observed version into a prefix and a suffix:

```java
var before = queue.get();
if (before.isEmpty()) return List.of();
int end = Math.min(limit, before.size());
var batch = List.copyOf(before.subList(0, end));
var rest = List.copyOf(before.subList(end, before.size()));
if (queue.compareAndSet(before, rest)) return batch;
// Retry from a fresh read; the prefix may now belong to another caller.
```

For group append, first take a private copy of the input, then append all of it to a copy of the observed queue and publish once. A failed publication must rebuild against the new queue. The list copies cost linear time but make the unit of atomicity explicit. Never deliver a candidate batch to an external dispatcher before the successful swap.

**Test to keep:** check both the returned prefix and the residual queue in the append-versus-take race. A test comparing only the union of IDs misses illegal interleaving and broken FIFO order.
