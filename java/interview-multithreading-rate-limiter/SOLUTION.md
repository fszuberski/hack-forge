# Debrief: an exact rolling quota

At time `now`, count successful admissions in `(now - window, now]`. The left edge is open: an admission exactly one window old no longer counts. Keep one timestamp per accepted **request**, including duplicates when requests arrive at the same instant. A set of timestamps would undercount that burst.

One single-JVM design uses a `ConcurrentHashMap<String, Deque<Long>>`. Create a deque once per client and use that deque as its lock. With positive `limit` and `windowNanos` and an injected `LongSupplier` for monotonic nanosecond ticks, the admission path is:

```java
boolean tryAcquire(String clientId) {
    var accepted = clients.computeIfAbsent(clientId, key -> new ArrayDeque<>());
    synchronized (accepted) {
        long now = ticker.getAsLong();
        while (!accepted.isEmpty() && now - accepted.getFirst() >= windowNanos) {
            accepted.removeFirst();
        }
        if (accepted.size() == limit) {
            return false;
        }
        accepted.addLast(now);
        return true;
    }
}
```

Sample time **inside** the lock. Otherwise two callers could sample in one order but append in the opposite order, breaking expiry from the head. The map handles concurrent first use; the lock makes expiry, the quota check, and recording the winner one decision for that client. No caller sleeps until quota is available. A caller can briefly wait to enter the critical section.

**Check the race.** Preload one of two permits, freeze time, and submit 20 attempts. Release the callers with a shared start signal, collect every result with a timeout, and count one success. Repeat from an absent key and count two. A passing race test exercises the contract; the reason it holds for every interleaving is that no two callers can spend the same client's last permit between the check and append.

**Costs and limits.** With quota `L`, a request can expire `L` timestamps. Deque work is amortized constant time per attempt because each timestamp enters and leaves at most once. Up to `L` timestamps remain per seen client; untouched clients remain in the map. Simply deleting idle deques is unsafe: a caller can already hold a reference to the old deque when another creates its replacement. If cleanup is required, coordinate removal and admission through the same per-key map operation rather than mutating detached deques.

**Changing the contract.** A fixed-window counter is smaller but can admit two full quotas across a window boundary. A token bucket allows a configured burst and then refills gradually. Neither enforces this exact rolling limit in general. With three independent JVMs the same client can spend three quotas; enforcing one shared quota requires coordinated admission. Whether to allow or reject traffic when that coordination fails is a product decision.
