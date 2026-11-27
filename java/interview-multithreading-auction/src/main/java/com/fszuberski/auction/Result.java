package com.fszuberski.auction;

import java.util.UUID;

public record Result(Decision decision, UUID bidId, UUID highestBidder, int currentPrice) {
}
