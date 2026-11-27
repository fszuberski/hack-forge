package com.fszuberski.auction;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class AuctionServiceTest {

    @Nested
    class Constructor {

        @ParameterizedTest
        @ValueSource(ints = {-1, -10, Integer.MIN_VALUE})
        void shouldThrowExceptionGivenAskingPriceIsLessThanZero(int askingPrice) {
            assertThrows(IllegalArgumentException.class, () -> new Auction(askingPrice));
        }
    }

    @Nested
    class Bid {

        @ParameterizedTest
        @ValueSource(ints = {1, 100, Integer.MAX_VALUE})
        void shouldAcceptBidGivenPriceAboveCurrentPrice(int bidPrice) {
            // given: an action with the current leadingPrice of 0
            var auction = new Auction(0);

            // when: bid is called with a bid leadingPrice higher than the current leadingPrice
            var uuid = UUID.randomUUID();
            var result = auction.bid(UUID.randomUUID(), uuid, bidPrice);

            // then: an accepted result is returned
            assertEquals(Decision.ACCEPTED, result.decision());

            // and: the result contains the current highest leadingBidder
            assertEquals(uuid, result.highestBidder());

            // and: the result contains the current leadingPrice
            assertEquals(bidPrice, result.currentPrice());
        }

        @ParameterizedTest
        @ValueSource(ints = { 1, 50, 100 })
        void shouldDeclineBidGivenPriceLessOrEqualToCurrentPrice(int bidPrice) {
            // given: an action with the current leadingPrice of 100
            var expectedHighestBidder = UUID.randomUUID();
            var auction = new Auction(0);
            auction.bid(UUID.randomUUID(), expectedHighestBidder, 100);

            // when: bid is called with a bid leadingPrice lowerOrEqual to the current leadingPrice
            var result = auction.bid(UUID.randomUUID(), UUID.randomUUID(), bidPrice);

            // then: a declined result is returned
            assertEquals(Decision.DECLINED, result.decision());

            // and: the result contains the current highest leadingBidder
            assertEquals(expectedHighestBidder, result.highestBidder());

            // and: the result contains the current leadingPrice
            assertEquals(100, result.currentPrice());
        }

        @Test
        void shouldDeclineBidGivenNullBidder() {
            // given: an auction with an asking leadingPrice
            var auction = new Auction(0);

            // when: bid is called with a null leadingBidder
            var result = auction.bid(UUID.randomUUID(), null, 1);

            // then: the bid is declined
            assertEquals(Decision.DECLINED, result.decision());
        }

        @ParameterizedTest
        @ValueSource(ints = { 0, -1, -100, Integer.MIN_VALUE })
        void shouldDeclineBidGivenPriceIsLessOrEqualToZero(int bidPrice) {
            // given: an action with the current leadingPrice of 100
            var expectedHighestBidder = UUID.randomUUID();
            var auction = new Auction(0);
            auction.bid(UUID.randomUUID(), expectedHighestBidder, 100);

            // when: bid is called with a bid leadingPrice lowerOrEqual to 0
            var result = auction.bid(UUID.randomUUID(), UUID.randomUUID(), bidPrice);

            // then: a declined result is returned
            assertEquals(Decision.DECLINED, result.decision());

            // and: the result contains the current highest leadingBidder
            assertEquals(expectedHighestBidder, result.highestBidder());

            // and: the result contains the current leadingPrice
            assertEquals(100, result.currentPrice());
        }

        @RepeatedTest(100)
        void shouldReturnHighestBidGivenConcurrentBids() {
            // given: an action with a current price of 100
            var auction = new Auction(100);

            // when: multiple customers bid concurrently
            var expectedWinningUUID = UUID.randomUUID();
            var expectedWinningAmount = 130;
            Callable<Result> randomBid = () -> auction.bid(UUID.randomUUID(), UUID.randomUUID(), ThreadLocalRandom.current().nextInt(90, 120));
            Callable<Result> expectedWinningBid = () -> auction.bid(UUID.randomUUID(), expectedWinningUUID, expectedWinningAmount);
            var bids = IntStream.rangeClosed(1, 25).mapToObj(i -> {
                if (i == 5) {
                    return expectedWinningBid;
                }

                return randomBid;
            }).toList();

            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                executor.invokeAll(bids)
                        .forEach(AuctionServiceTest.this::getFutureValue);
            } catch (Exception e) {
                fail("test setup failure", e);
            }

            // then: the current leading bid is as expected
            var currentLeadingBid = auction.auctionState();
            assertNotNull(currentLeadingBid);
            assertEquals(expectedWinningUUID, currentLeadingBid.leadingBidder());
            assertEquals(expectedWinningAmount, currentLeadingBid.leadingPrice());
        }

        @RepeatedTest(100)
        void shouldReturnOriginalResultGivenSubsequentBidWithTheSameBidId() {
            // given: an action with a current price of 100
            var auction = new Auction(100);

            // and: multiple customers bid concurrently
            var expectedBidId = UUID.randomUUID();
            System.out.printf("expectedBidId: %s%n", expectedBidId);
            var expectedBidderId = UUID.randomUUID();
            var expectedAmount = 115;
            Callable<Result> randomBid = () -> auction.bid(UUID.randomUUID(), UUID.randomUUID(), ThreadLocalRandom.current().nextInt(90, 120));
            Callable<Result> inspectedBid = () -> auction.bid(expectedBidId, expectedBidderId, expectedAmount);
            var bids = IntStream.rangeClosed(1, 25).mapToObj(i -> {
                if (i == 5) {
                    return inspectedBid;
                }

                return randomBid;
            }).toList();

            List<Result> originalResults = List.of();
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                originalResults = executor.invokeAll(bids)
                        .stream()
                        .map(AuctionServiceTest.this::getFutureValue)
                        .toList();
            } catch (Exception e) {
                fail("test setup failure", e);
            }

            // when: bid is invoked with a previously used bid id
            var subsequentBidderId = UUID.randomUUID();
            var subsequentAmount = 125;
            var secondBidResult = auction.bid(expectedBidId, subsequentBidderId, subsequentAmount);

            // then: the subsequent bid result matches the original result
            var originalInspectedResultOpt = originalResults
                    .stream()
                    .filter(result -> expectedBidId.equals(result.bidId()))
                    .findAny();

            assertTrue(originalInspectedResultOpt.isPresent());
            var originalInspectedResult = originalInspectedResultOpt.get();

            assertEquals(originalInspectedResult.bidId(), secondBidResult.bidId());
            assertEquals(originalInspectedResult.decision(), secondBidResult.decision());
            assertEquals(originalInspectedResult.highestBidder(), secondBidResult.highestBidder());
            assertEquals(originalInspectedResult.currentPrice(), secondBidResult.currentPrice());

            // when: close is invoked
            auction.close();

            // and another bid is invoked with a previously used bid id
            var thirdBidResult = auction.bid(expectedBidId, subsequentBidderId, subsequentAmount);

            assertEquals(originalInspectedResult.bidId(), thirdBidResult.bidId());
            assertEquals(originalInspectedResult.decision(), thirdBidResult.decision());
            assertEquals(originalInspectedResult.highestBidder(), thirdBidResult.highestBidder());
            assertEquals(originalInspectedResult.currentPrice(), thirdBidResult.currentPrice());

        }
    }

    @Nested
    class Close {

        @Test
        void shouldReturnNullGivenNoWinningBidder() {
            // given: an action with an asking price of 100
            var auction = new Auction(100);

            // when: close is invoked
            var resultOpt = auction.close();

            // then: the returned winner is empty
            assertTrue(resultOpt.isEmpty());
        }

        @Test
        void shouldReturnTheWinningBid() {
            // given: an action with a winning bid
            var auction = new Auction(0);
            var expectedWinnerUuid = UUID.randomUUID();
            var expectedWinnerPrice = 100;
            auction.bid(UUID.randomUUID(), expectedWinnerUuid, 100);

            // when: close is invoked
            var resultOpt = auction.close();

            // then: the expected winner is returned
            assertNotNull(resultOpt);
            assertTrue(resultOpt.isPresent());

            var result = resultOpt.get();
            assertEquals(expectedWinnerUuid, result.bidder());
            assertEquals(expectedWinnerPrice, result.price());
        }

        @RepeatedTest(100)
        void shouldReturnTheSameWinnerOnSubsequentCloses() {
            // given: an action with a winning bid
            var auction = new Auction(0);
            var expectedWinnerUuid = UUID.randomUUID();
            var expectedWinnerPrice = 100;
            auction.bid(UUID.randomUUID(), expectedWinnerUuid, 100);

            // and: close is invoked
            var resultOpt = auction.close();

            // when: a subsequent close is invoked
            var resultOpt2 = auction.close();

            // then: the expected winner is returned
            assertNotNull(resultOpt);
            assertTrue(resultOpt.isPresent());

            var result = resultOpt.get();
            assertEquals(expectedWinnerUuid, result.bidder());
            assertEquals(expectedWinnerPrice, result.price());

            // and: the winner is the same on subsequent calls
            assertNotNull(resultOpt2);
            assertTrue(resultOpt2.isPresent());

            var result2 = resultOpt2.get();
            assertEquals(expectedWinnerUuid, result2.bidder());
            assertEquals(expectedWinnerPrice, result2.price());
        }

        @RepeatedTest(100)
        void shouldNotUpdateWinnerOnceClosed() {

            // given: an action with the current leadingPrice of 100
            var auction = new Auction(90);
            auction.bid(UUID.randomUUID(), UUID.randomUUID(), 100); // forces the winner to be present

            // when: multiple customers bid concurrently
            // and: a close happens while bids are being processed
            Callable<Result> randomBid = () -> auction.bid(UUID.randomUUID(), UUID.randomUUID(), ThreadLocalRandom.current().nextInt(95, 200));
            var bids = IntStream.rangeClosed(1, 25).mapToObj(_ -> randomBid).toList();

            Optional<Winner> closeResultOpt = Optional.empty();
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var bidFutures = executor.invokeAll(bids);
                closeResultOpt = executor.submit(auction::close).get();

                // wait for processing to finish
                bidFutures.forEach(AuctionServiceTest.this::getFutureValue);
            } catch (Exception e) {
                fail("test setup failure", e);
            }

            // then: a subsequent close result returns the same result as the previous close
            Optional<Winner> subsequentCloseResultOpt = auction.close();

            assertTrue(closeResultOpt.isPresent());
            assertTrue(subsequentCloseResultOpt.isPresent());
            var closeResult = closeResultOpt.get();
            var subsequentCloseResult = subsequentCloseResultOpt.get();

            assertEquals(closeResult.bidder(), subsequentCloseResult.bidder());
            assertEquals(closeResult.price(), subsequentCloseResult.price());
        }
    }

    private <T> T getFutureValue(Future<T> future) {
        try {
            return future.get(1, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}