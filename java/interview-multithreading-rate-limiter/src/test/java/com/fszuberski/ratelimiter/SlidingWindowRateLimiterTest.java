package com.fszuberski.ratelimiter;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class SlidingWindowRateLimiterTest {

    @Nested
    class Constructor {

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100, Integer.MIN_VALUE})
        void shouldThrowExceptionGivenMaximumPermitsPerSecondIsEqualToOrLessThan0(int value) {
            assertThrows(IllegalArgumentException.class, () -> new SlidingWindowRateLimiter(value));
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 100, Integer.MAX_VALUE})
        void shouldInstantiateInstance() {
            var result = new SlidingWindowRateLimiter(100);
            assertNotNull(result);
        }
    }


    @Nested
    class TryAcquirePermit {

        @RepeatedTest(100)
        void shouldReturnAllowMaximumAmountOfPermitsForAnUnseenCaller() {
            // given
            var clientId1 = UUID.randomUUID();
            var clientId2 = UUID.randomUUID();
            var rateLimiter = new SlidingWindowRateLimiter(2);
            // and: client1 permits exhausted
            rateLimiter.tryAcquirePermit(clientId1);
            rateLimiter.tryAcquirePermit(clientId1);

            // when: 20 concurrent requests for the same client2 permit
            Callable<Result> callable = () -> rateLimiter.tryAcquirePermit(clientId2);
            var callables = IntStream.rangeClosed(1, 20)
                    .mapToObj(_ -> callable)
                    .toList();

            List<Result> results = List.of();
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                results = executor.invokeAll(callables)
                        .stream()
                        .map(SlidingWindowRateLimiterTest.this::getFutureResult)
                        .toList();
            } catch (Exception e) {
                fail("test setup failure", e);
            }

            // then
            var grouped = results.stream().collect(Collectors.groupingBy(Result::decision));

            var allowed = grouped.get(Decision.ALLOW);
            var denied = grouped.get(Decision.DENY);

            assertEquals(2, allowed.size());
            assertEquals(18, denied.size());
        }

        @RepeatedTest(100)
        void shouldAllowOnlyOneRequestGivenMultipleConcurrentRequestsFromTheSameClient() {
            // given
            var clientId = UUID.randomUUID();
            var rateLimiter = new SlidingWindowRateLimiter(2);
            // and: one permit available
            rateLimiter.tryAcquirePermit(clientId);

            // when: 20 concurrent requests for the same permit
            Callable<Result> callable = () -> rateLimiter.tryAcquirePermit(clientId);
            var callables = IntStream.rangeClosed(1, 20)
                    .mapToObj(_ -> callable)
                    .toList();

            List<Result> results = List.of();
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                results = executor.invokeAll(callables)
                        .stream()
                        .map(SlidingWindowRateLimiterTest.this::getFutureResult)
                        .toList();
            } catch (Exception e) {
                fail("test setup failure", e);
            }

            // then
            var grouped = results.stream().collect(Collectors.groupingBy(Result::decision));

            var allowed = grouped.get(Decision.ALLOW);
            var denied = grouped.get(Decision.DENY);

            assertEquals(1, allowed.size());
            assertEquals(19, denied.size());
        }

        @Test
        void shouldNotChangeQuotaAndQuotaRefreshTimeForClientGivenRequestsFromADifferentClient() {
            // given
            var now = Instant.now();
            var clock = Mockito.mock(Clock.class);
            var clientId1 = UUID.randomUUID();
            var rateLimiter = new SlidingWindowRateLimiter(2, clock);

            // client1 request at t0
            when(clock.instant()).thenReturn(now);
            rateLimiter.tryAcquirePermit(clientId1);

            // two client2 requests at t1 and t2
            var clientId2 = UUID.randomUUID();
            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(200)));
            rateLimiter.tryAcquirePermit(clientId2);

            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(500)));
            rateLimiter.tryAcquirePermit(clientId2);

            // when: client1 calls tryAcquire at t0 + 1000ms
            // (should have 2 permits for client1 at this point)
            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(1000)));
            var result = rateLimiter.tryAcquirePermit(clientId1);

            // then
            assertEquals(Decision.ALLOW, result.decision());
            assertEquals(1, result.permitsLeft());
        }

        @Test
        void shouldReturnAllowGivenPermitsExhaustedForAnotherClient() {
            // given
            var clientId1 = UUID.randomUUID();
            var rateLimiter = new SlidingWindowRateLimiter(2);
            // and: permits exhausted for client1
            rateLimiter.tryAcquirePermit(clientId1);
            rateLimiter.tryAcquirePermit(clientId1);

            // when
            var clientId2 = UUID.randomUUID();
            var result = rateLimiter.tryAcquirePermit(clientId2);

            // then
            assertEquals(Decision.ALLOW, result.decision());
            assertEquals(1, result.permitsLeft());
        }

        @Test
        void shouldReturnAllowGivenFirstAndLastRequestAreExactlyOneSecondApart() {
            // given
            var clientId = UUID.randomUUID();
            var now = Instant.now();
            var clock = Mockito.mock(Clock.class);
            var rateLimiter = new SlidingWindowRateLimiter(2, clock);

            when(clock.instant()).thenReturn(now);
            var preResult1 = rateLimiter.tryAcquirePermit(clientId);
            assertEquals(Decision.ALLOW, preResult1.decision());
            assertEquals(1, preResult1.permitsLeft());

            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(500)));
            var preResult2 = rateLimiter.tryAcquirePermit(clientId);
            assertEquals(Decision.ALLOW, preResult2.decision());
            assertEquals(0, preResult2.permitsLeft());

            // when
            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(1000)));
            var result = rateLimiter.tryAcquirePermit(clientId);

            // then
            assertEquals(Decision.ALLOW, result.decision());
            assertEquals(0, result.permitsLeft());

        }

        @Test
        void shouldReturnDenyGivenThreeRequestsWithinOneSecond() {
            // given
            var clientId = UUID.randomUUID();
            var now = Instant.now();
            var clock = Mockito.mock(Clock.class);
            var rateLimiter = new SlidingWindowRateLimiter(2, clock);

            when(clock.instant()).thenReturn(now);
            var preResult1 = rateLimiter.tryAcquirePermit(clientId);
            assertEquals(Decision.ALLOW, preResult1.decision());
            assertEquals(1, preResult1.permitsLeft());

            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(500)));
            var preResult2 = rateLimiter.tryAcquirePermit(clientId);
            assertEquals(Decision.ALLOW, preResult2.decision());
            assertEquals(0, preResult2.permitsLeft());

            // when
            when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(999)));
            var result = rateLimiter.tryAcquirePermit(clientId);

            // then
            assertEquals(Decision.DENY, result.decision());
            assertEquals(0, result.permitsLeft());
        }

        @Test
        void shouldReturnAllowGivenNoPreviousCallsForClient() {
            // given
            var clientId = UUID.randomUUID();
            var rateLimiter = new SlidingWindowRateLimiter(2);

            // when
            var result = rateLimiter.tryAcquirePermit(clientId);

            // then
            assertEquals(Decision.ALLOW, result.decision());
            assertEquals(1, result.permitsLeft());
        }

        @RepeatedTest(1000)
        void shouldReturnDenyGivenPermitsDepletedForClient() {
            // given
            var clientId = UUID.randomUUID();
            var rateLimiter = new SlidingWindowRateLimiter(2);

            Callable<Result> callable = () -> rateLimiter.tryAcquirePermit(clientId);
            // when
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                //noinspection ResultOfMethodCallIgnored
                executor.invokeAll(List.of(callable, callable))
                        .stream()
                        .map(SlidingWindowRateLimiterTest.this::getFutureResult)
                        .toList();

            } catch (Exception e) {
                fail("test setup failure", e);
            }

            var result = rateLimiter.tryAcquirePermit(clientId);

            // then
            assertEquals(Decision.DENY, result.decision());
            assertEquals(0, result.permitsLeft());
        }
    }

    private <T> T getFutureResult(Future<T> future) {
        try {
           return future.get(1, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}