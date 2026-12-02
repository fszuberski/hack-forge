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

class PermitBucketRateLimiterTest {

    @Nested
    class Constructor {

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100, Integer.MIN_VALUE})
        void shouldThrowExceptionGivenPassedMaximumPermitsAllowedIsNonPositive(int value) {
            assertThrows(IllegalArgumentException.class, () -> new PermitBucketRateLimiter(value));
        }

        // todo: check clock not null

        @ParameterizedTest
        @ValueSource(ints = {1, 100, Integer.MAX_VALUE})
        void shouldInstantiateObject(int value) {
            // when
            var result = new PermitBucketRateLimiter(value);

            // then
            assertNotNull(result);
        }

    }

    @Nested
    class TryAcquirePermit {

        @Test
        void shouldAllowGivenPermitsAvailable() {
            // given
            var clientId = UUID.randomUUID();
            var rateLimiter = new PermitBucketRateLimiter(2);

            // then
            var result = rateLimiter.tryAcquirePermit(clientId);

            // when
            assertEquals(Decision.ALLOW, result.decision());
            assertEquals(1, result.permitsLeft());
        }

        @RepeatedTest(100)
        void shouldDenyRequestGivenNoPermitsAvailableAfter() {
            // given
            var clientId = UUID.randomUUID();
            var rateLimiter = new PermitBucketRateLimiter(2);

            // and: permits are exhausted
            Callable<Result> callable = () -> rateLimiter.tryAcquirePermit(clientId);
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                //noinspection ResultOfMethodCallIgnored
                executor.invokeAll(List.of(callable, callable))
                        .stream()
                        .map(PermitBucketRateLimiterTest.this::getFutureValue)
                        .toList();
            } catch (Exception e) {
                fail("test setup failure");
            }

            // when
            var result = rateLimiter.tryAcquirePermit(clientId);

            // then
            assertEquals(Decision.DENY, result.decision());
            assertEquals(0, result.permitsLeft());
        }

        @Test
        void shouldDenyRequestGivenThirdRequestIsWithinTheSameTimeWindow() {
            {
                // given
                var clientId = UUID.randomUUID();
                var now = Instant.now();
                var clock = Mockito.mock(Clock.class);
                when(clock.instant()).thenReturn(now);
                var rateLimiter = new PermitBucketRateLimiter(2, clock);

                // and request at t0
                when(clock.instant()).thenReturn(now);
                rateLimiter.tryAcquirePermit(clientId);

                // and request at t1
                when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(900)));
                rateLimiter.tryAcquirePermit(clientId);

                // when request at t2 (less than refresh time)
                when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(999)));
                var result = rateLimiter.tryAcquirePermit(clientId);

                // then
                assertEquals(Decision.DENY, result.decision());
                assertEquals(0, result.permitsLeft());
            }
        }

        @Test
        void shouldAllowRequestGivenThirdRequestIsInTheNextTimeWindow() {
            {
                // given
                var clientId = UUID.randomUUID();
                var now = Instant.now();
                var clock = Mockito.mock(Clock.class);
                when(clock.instant()).thenReturn(now);
                var rateLimiter = new PermitBucketRateLimiter(2, clock);

                // and request at t0
                when(clock.instant()).thenReturn(now);
                rateLimiter.tryAcquirePermit(clientId);

                // and request at t1
                when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(900)));
                rateLimiter.tryAcquirePermit(clientId);

                // when
                when(clock.instant()).thenReturn(now.plus(Duration.ofMillis(1000)));
                var result = rateLimiter.tryAcquirePermit(clientId);

                // then
                assertEquals(Decision.ALLOW, result.decision());
                assertEquals(0, result.permitsLeft());
            }
        }

        @Test
        void shouldAllowClientBRequestGivenClientAExhaustedPermits() {
            // given
            var clientIdA = UUID.randomUUID();
            var clientIdB = UUID.randomUUID();

            var now = Instant.now();
            var clock = Mockito.mock(Clock.class);
            when(clock.instant()).thenReturn(now);
            var rateLimiter = new PermitBucketRateLimiter(2, clock);

            // and: clientA permits exhausted
            rateLimiter.tryAcquirePermit(clientIdA);
            rateLimiter.tryAcquirePermit(clientIdA);

            // when
            var result = rateLimiter.tryAcquirePermit(clientIdB);

            // then
            assertEquals(Decision.ALLOW, result.decision());
            assertEquals(1, result.permitsLeft());
        }

        @RepeatedTest(100)
        void shouldAllowOnlyOneRequestToObtainAPermitGivenOnePermitExists() {
            // given
            var clientId = UUID.randomUUID();
            var rateLimiter = new PermitBucketRateLimiter(2);
            // and: one permit remains
            rateLimiter.tryAcquirePermit(clientId);

            // when
            Callable<Result> callable = () -> rateLimiter.tryAcquirePermit(clientId);
            var callables = IntStream
                    .rangeClosed(1, 20)
                    .mapToObj(_ -> callable)
                    .toList();

            List<Result> callableResults = List.of();
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                callableResults = executor.invokeAll(callables)
                        .stream()
                        .map(PermitBucketRateLimiterTest.this::getFutureValue)
                        .toList();
            } catch (Exception e) {
                fail("test setup failure");
            }

            // then
            var grouped = callableResults.stream().collect(Collectors.groupingBy(Result::decision));

            var allowed = grouped.get(Decision.ALLOW);
            assertEquals(1, allowed.size());

            var denied = grouped.get(Decision.DENY);
            assertEquals(19, denied.size());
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