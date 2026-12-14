# Debrief: count actual calls

Gate the call on terminal state and due time. `now.isBefore(due)` skips; equality proceeds. Increment the attempt count only on a real call. Classify the result **before** checking exhaustion: `REFER` is a successfully delivered screening outcome, not a transient service failure.

```java
Duration localDelay = Duration.ofSeconds(attempts == 1 ? 2 : 4);
Duration delay = localDelay.compareTo(retryAfter) >= 0 ? localDelay : retryAfter;
Instant due = now.plus(delay);
```

This fragment is for a retryable failure with budget remaining; use zero for an absent hint. Compute from `now`, not from the previous deadline. One call per tick prevents a catch-up loop from spending the entire budget at once.

With `BUSY(8s), timeout, CLEAR` and the six ticks in the brief, the provider sees the same ID at 0, 10 and 14; the terminal count is three. Swapping the last result for `BUSY` yields exhausted with no deadline. In production a timeout leaves the remote outcome unknown; the stable ID helps only if the remote provider supports idempotent requests.
