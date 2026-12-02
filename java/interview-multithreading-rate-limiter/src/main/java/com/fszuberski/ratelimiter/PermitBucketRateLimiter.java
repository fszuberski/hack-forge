package com.fszuberski.ratelimiter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PermitBucketRateLimiter {

    private final static int TOKENS_REFRESHED_PER_SECOND = 1;

    private final int maximumPermits;
    private final Clock clock;

    private final ConcurrentHashMap<UUID, ClientState> stateMap;

    public PermitBucketRateLimiter(int maximumPermits) {
        this(maximumPermits, Clock.systemUTC());
    }

    public PermitBucketRateLimiter(int maximumPermits, Clock clock) {
        if (maximumPermits <= 0) {
            throw new IllegalArgumentException("maximum permits must be non-negative");
        }

        this.maximumPermits = maximumPermits;
        this.clock = clock;
        this.stateMap = new ConcurrentHashMap<>();
    }

    public Result tryAcquirePermit(UUID clientId) {

        while (true) {
            var clientStateBefore = stateMap.computeIfAbsent(clientId, (_) -> new ClientState(maximumPermits, clock.instant()));

            var now = clock.instant();
            var elapsedSeconds = Duration.between(clientStateBefore.lastRefresh(), now).getSeconds();
            var permitsRemaining = (int) Math.min(maximumPermits, clientStateBefore.permitsRemaining() + (elapsedSeconds * TOKENS_REFRESHED_PER_SECOND));

            if (permitsRemaining == 0) {
                return new Result(Decision.DENY, clientStateBefore.permitsRemaining());
            }

            var clientStateAfter = new ClientState(permitsRemaining - 1, clientStateBefore.lastRefresh().plus(Duration.ofSeconds(elapsedSeconds)));
            if (stateMap.replace(clientId, clientStateBefore, clientStateAfter))  {
                return new Result(Decision.ALLOW, clientStateAfter.permitsRemaining());
            }
        }


    }

    private record ClientState(int permitsRemaining, Instant lastRefresh) {

    }
}
