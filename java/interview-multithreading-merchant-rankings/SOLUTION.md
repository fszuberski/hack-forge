# Debrief: keep the purchase as the source of truth

For a small book, store purchases by ID and derive totals on demand. A correction then changes one record instead of coordinating a debit to one aggregate and a credit to another. Read one immutable version for each ranking:

```java
var totals = new HashMap<String, Long>();
for (var purchase : purchases.get().values()) {
    totals.merge(purchase.merchant(), purchase.cents(), Long::sum);
}
return totals.entrySet().stream()
        .map(e -> new Ranking(e.getKey(), e.getValue()))
        .sorted(Comparator.comparingLong(Ranking::cents).reversed()
                .thenComparing(Ranking::merchant))
        .limit(k)
        .toList();
```

Here `purchases` is an atomic reference to an immutable map and `Ranking` is an immutable record. For record or correct, check the ID in the observed map, copy, replace the purchase, and CAS. On failure check again. Totals take one pass over purchases; sorting costs `O(m log m)` for `m` merchants. If ranking reads dominate, precomputing totals is an option, but then publish both the purchases and totals as one state.

**Test to keep:** record A:700 and B:300. Move A's purchase to B for 500 while reading the top two. The only legal answers are `[A:700, B:300]` and `[B:800]`. This catches partial aggregate updates that a final-state assertion misses.
