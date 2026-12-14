# Debrief: a turn belongs to a partner, FIFO belongs to its cases

Maintain a deque of partner IDs, a map from active partner to its nonempty case deque, and a set of all accepted `(partner, case)` pairs. On submission check the pair first. Append the partner to the turn deque only if creating its case deque. On dispatch from a nonempty scheduler:

```java
var partner = turns.removeFirst();
var cases = pending.get(partner);
var result = new Case(partner, cases.removeFirst());
if (cases.isEmpty()) {
    pending.remove(partner);
} else {
    turns.addLast(partner);
}
return Optional.of(result);
```

At each public method boundary, every nonempty partner appears in `turns` exactly once. Existing turns stay ahead of later arrivals. This gives amortized constant-time deque operations and expected constant-time index lookups. The lifetime duplicate rule, unlike scheduling, requires memory even for finished cases.

**Trace:** Submit P1,Q1; dispatch P1. Submit duplicate P1, then R1, then new P2. The remaining order must be Q1,R1,P2. Enqueuing P before checking for duplicates can give P an early or empty turn.
