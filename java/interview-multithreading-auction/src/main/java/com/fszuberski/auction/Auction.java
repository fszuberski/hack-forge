package com.fszuberski.auction;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class Auction {

    private final AtomicReference<AuctionState> state;
    private final ConcurrentHashMap<UUID, Result> resultHistory;

    public Auction(int askingPrice) {
        if (askingPrice < 0) {
            throw new IllegalArgumentException("asking asking price cannot be negative");
        }

        this.state = new AtomicReference<>(new AuctionState(askingPrice));
        this.resultHistory = new ConcurrentHashMap<>();
    }

    public AuctionState auctionState() {
        return state.get();
    }

    public Result bid(UUID bidId, UUID bidder, int bidPrice) {
        System.out.printf("bid called, bidId=%s bidder=%s, bidPrice=%d%n", bidId, bidder, bidPrice);
        if (bidder == null || bidPrice <= 0) {
            var currentLeadingBid = state.get();
            return new Result(
                    Decision.DECLINED,
                    bidId,
                    currentLeadingBid.leadingBidder(),
                    currentLeadingBid.leadingPrice()
            );
        }

        return resultHistory.computeIfAbsent(bidId, _ -> {
            var computedState = state.updateAndGet(
                    auctionState -> auctionState.isOpen() && bidPrice > auctionState.leadingPrice()
                            ? new AuctionState(State.OPEN, bidId, bidder, bidPrice)
                            : auctionState);

            var bidAccepted = computedState.isOpen() &&
                    Objects.equals(computedState.leadingBidder(), bidder) && computedState.leadingPrice() == bidPrice;

            return new Result(
                    bidAccepted ? Decision.ACCEPTED : Decision.DECLINED,
                    bidId,
                    computedState.leadingBidder(),
                    computedState.leadingPrice()
            );
        });
    }

    public Optional<Winner> close() {
        System.out.println("close called");
        var finalAuctionState = state.updateAndGet(current ->
                State.OPEN.equals(current.currentState())
                        ? new AuctionState(State.CLOSED, current.bidId(), current.leadingBidder(), current.leadingPrice())
                        : current
        );

        if (Objects.isNull(finalAuctionState.leadingBidder())) {
            return Optional.empty();
        }

        return Optional.of(new Winner(finalAuctionState.leadingBidder(), finalAuctionState.leadingPrice()));
    }

}
