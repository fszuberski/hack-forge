# Debrief: multiply along a path, add across paths

Define each node's result as a map of people to fractions **of that node**, independent of how you reached it. A person maps to themselves with fraction one. For each direct owner of a company, scale that owner's map and accumulate:

```java
BigDecimal fraction = BigDecimal.valueOf(basisPoints, 4);
for (var share : ownerTotals.entrySet()) {
    totals.merge(share.getKey(), fraction.multiply(share.getValue()), BigDecimal::add);
}
```

Cache completed maps. Keep a separate set of nodes on the current recursion path: revisiting a completed H is valid, revisiting an active H is a cycle. Validate each reachable company's direct list before publishing its result. Compare fractions with `compareTo(new BigDecimal("0.25")) >= 0`; `BigDecimal.equals` also compares scale.

In the diamond, reuse H's `{Ada:0.8}` twice. Each branch contributes `0.5 × 0.4 × 0.8 = 0.16`. Globally skipping an already visited H loses half of Ada's stake; enumerating every path instead can repeat exponentially much work. Memoizing maps trades storage for reuse.
