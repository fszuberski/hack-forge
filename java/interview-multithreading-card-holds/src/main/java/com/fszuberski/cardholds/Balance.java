package com.fszuberski.cardholds;

import java.util.Map;
import java.util.UUID;

public record Balance(long available, long hold, Map<UUID, Long> holds) {

    public long fundsAvailable() {
        return available - hold;
    }
}
