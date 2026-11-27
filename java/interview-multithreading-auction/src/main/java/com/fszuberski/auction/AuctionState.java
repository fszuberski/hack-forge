package com.fszuberski.auction;

import java.util.Objects;
import java.util.UUID;

public record AuctionState(State currentState, UUID bidId, UUID leadingBidder, int leadingPrice) {

    public AuctionState(int askingPrice) {
        this(State.OPEN, null, null, askingPrice);
    }

    public boolean isOpen() {
        return Objects.equals(State.OPEN, currentState);
    }
}
