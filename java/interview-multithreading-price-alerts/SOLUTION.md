# Debrief: a tick consumes a set

Atomic removal per ID prevents double-firing an individual alert, but two ticks could each take half of the same eligible set. Treat a tick as one transition on the set of armed alerts. One simple design stores an immutable map in an atomic reference:

```java
var before = armed.get();
var fired = before.values().stream()
        .filter(a -> a.instrument().equals(instrument) && a.target() <= price)
        .map(Alert::id)
        .collect(Collectors.toUnmodifiableSet());
if (fired.isEmpty()) return fired;
var remaining = new HashMap<>(before);
fired.forEach(remaining::remove);
if (armed.compareAndSet(before, Map.copyOf(remaining))) return fired;
// Retry and recompute the matching set.
```

Registration and cancellation also publish through the same reference. With fresh IDs, absence is enough to reject cancellation; no history of fired IDs is needed. A registration after a high tick does not fire retroactively. A global map is easy to reason about but makes ticks scan unrelated instruments and unrelated writes contend.

**Test to keep:** arm two eligible IDs, then issue two ticks. Compare the *pair of result sets*, not just their union. `{A}` and `{B}` would have the right union but cannot arise from two serial ticks.
