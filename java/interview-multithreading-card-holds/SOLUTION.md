# Debrief: posted is not available

Start with `available = posted - sum(active holds)`. Reserving affects only the second term. Capture reduces posted funds **and** removes the full reservation; subtracting the captured amount from availability again double-charges the customer.

For one card, keep one immutable state with posted cents and a map of active or finished hold IDs. For example, inside a capture retry loop, after validating the active hold and amount:

```java
var holds = new HashMap<>(before.holds());
holds.put(id, Finished.INSTANCE);
var after = new State(before.posted() - captured, Map.copyOf(holds));
if (card.compareAndSet(before, after)) {
    return true;
}
```

On failure, reread and validate again: a reversal might have won. All mutations use the same reference. A snapshot reads it once before calculating both balances. This avoids inconsistent reads without a lock, at the cost of copying the hold map on writes and retaining finished IDs for deduplication.

**Race oracle:** after reserving 70 from 100, race capture of 50 with reversal. A capture win means `(posted=50, available=50)`; a reversal win means `(100, 100)`. Check the winner's result against the balances, not just that one call returned true.
