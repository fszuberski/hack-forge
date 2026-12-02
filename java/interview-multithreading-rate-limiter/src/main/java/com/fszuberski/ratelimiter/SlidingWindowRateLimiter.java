package com.fszuberski.ratelimiter;

import java.time.Clock;
import java.util.LinkedList;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowRateLimiter {

    private final int maximumPermits;
    private final Clock clock;
    private final ConcurrentHashMap<UUID, LinkedList<Long>> requestTimes;

    public SlidingWindowRateLimiter(int maximumPermits) {
        this(maximumPermits, Clock.systemUTC());
    }

    public SlidingWindowRateLimiter(int maximumPermits, Clock clock) {
        if (maximumPermits <= 0) {
            throw new IllegalArgumentException("maximumPermits must be a positive number");
        }

        this.maximumPermits = maximumPermits;
        this.clock = clock;
        this.requestTimes = new ConcurrentHashMap<>();
    }

    public Result tryAcquirePermit(UUID clientId) {
        var timestamps = requestTimes.computeIfAbsent(clientId, _ -> new LinkedList<>());
        synchronized (timestamps) {
            var now = clock.instant().toEpochMilli();

            while (!timestamps.isEmpty() && timestamps.getLast() <= (now - 1000)) {
                timestamps.removeLast();
            }

            if (maximumPermits > timestamps.size()) {
                timestamps.addFirst(now);
                return new Result(Decision.ALLOW, maximumPermits - timestamps.size());
            }

            return new Result(Decision.DENY, 0);
        }
    }

}
