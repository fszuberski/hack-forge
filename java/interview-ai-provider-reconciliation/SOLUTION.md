# Debrief: reduce each side before joining

The simple oracle can enumerate keys, filter each side by key and cutoff, find the maximum timestamp and collect statuses there. It's readable but repeated scans grow expensive. For the optimized version, index each side independently. An accumulator needs the timestamp and **all distinct statuses at that timestamp**:

```java
record Latest(Instant at, Set<Status> statuses) {}
```

Skip future rows. A newer eligible row replaces both timestamp and statuses; an equal timestamp unions statuses; an older row is ignored. Because there are only two statuses, the work per row is bounded. Iterating the union of keys, classify ambiguity first, then absence, then disagreement. Sort only the emitted findings. For N rows, K eligible keys and F findings, expected time with hash maps is O(N + F log F) and auxiliary space is O(K + F).

**Counterexample for a generated merge:** local `A:(10,CLEAR),(10,REVIEW),(11,CLEAR)`, provider `A:(11,CLEAR)`. At cutoff 10 return `AMBIGUOUS`, not `LOCAL_ONLY`. At cutoff 11 return no findings. Reverse both input lists and repeat. “Keep first”, “keep last” and “once ambiguous, always ambiguous” each get at least one result wrong.
