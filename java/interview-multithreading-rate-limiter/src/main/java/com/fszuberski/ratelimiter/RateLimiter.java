package com.fszuberski.ratelimiter;

import java.util.UUID;

public interface RateLimiter {

    Result tryAcquirePermit(UUID clientId);
}
