package com.fszuberski.loadbalancer;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class LoadBalancerTest {

    @Nested
    class RoundRobinSelection {

        @RepeatedTest(100)
        void shouldReturnEqualNumberOfCallsToEachBackend() {
            // given
            var lb = new LoadBalancer(SelectionStrategy.ROUND_ROBIN.get());
            lb.register("A");
            lb.register("B");
            lb.register("C");

            Callable<Optional<String>> selectCallable = lb::select;
            var calls = IntStream.rangeClosed(1, 30)
                    .mapToObj(_ -> selectCallable)
                    .toList();

            List<String> results = List.of();
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                results = executor.invokeAll(calls)
                        .stream()
                        .map(LoadBalancerTest.this::getFutureResult)
                        .map(optional -> optional.orElse(null))
                        .toList();
            } catch (Exception e) {
                fail("test setup failure", e);
            }

            // then
            var grouped = results.stream()
                    .collect(Collectors.groupingBy(result -> result));

            assertEquals(3, grouped.size());
            assertEquals(10, grouped.get("A").size());
            assertEquals(10, grouped.get("B").size());
            assertEquals(10, grouped.get("C").size());
        }

    }

    @Nested
    class RemoveLiveBackends {

        @Test
        void shouldReturnEmptySelectionAfterRemovalOfLastElement() {
            // given
            var lb = new LoadBalancer();
            lb.register("A");
            lb.deregister("A");

            // when
            var result = lb.select();

            // then
            assertTrue(result.isEmpty());
        }

        // painful / black box testing
        @RepeatedTest(100)
        void deregistrationSurvivorsShouldRetainTheirOrder() {
            // given
            var lb = new LoadBalancer();
            lb.register("A");
            lb.register("B");
            lb.register("C");

            // when
            var deregistrationResult = lb.deregister("B");

            // then
            assertEquals(RegistrationResult.SUCCESS, deregistrationResult);

            var activeAddresses = lb.getActiveAddresses();
            assertEquals(2, activeAddresses.size());
            assertEquals("A", activeAddresses.getFirst());
            assertEquals("C", activeAddresses.get(1));
        }

        @Test
        void shouldSucceedInRemovingGivenAddressExists() {
            // given
            var lb = new LoadBalancer();
            lb.register("A");

            // when
            var deregistrationResult = lb.deregister("A");

            // then
            assertEquals(RegistrationResult.SUCCESS, deregistrationResult);
        }

        @Test
        void shouldFailInRemovingAddressGivenAddressDoesNotExist() {
            // given
            var lb = new LoadBalancer();
            lb.register("A");

            // when
            var deregistrationResult = lb.deregister("B");

            // then
            assertEquals(RegistrationResult.FAILURE, deregistrationResult);
        }

        @Test
        void shouldFailInRemovingAddressGivenNoAddressesRegistered() {
            // given
            var lb = new LoadBalancer();

            // when
            var deregistrationResult = lb.deregister("A");

            // then
            assertEquals(RegistrationResult.FAILURE, deregistrationResult);
        }

        @Test
        void shouldReturnAllActiveAddresses() {
            // given
            var lb = new LoadBalancer();
            lb.register("A");
            lb.register("B");
            lb.register("C");

            // when
            var result = lb.getActiveAddresses();

            // then
            assertEquals(3, result.size());
            assertEquals("A", result.getFirst());
            assertEquals("B", result.get(1));
            assertEquals("C", result.get(2));
        }

        @Test
        void shouldReturnEmptyListGivenNoActiveAddresses() {
            // given
            var lb = new LoadBalancer();

            // when
            var result = lb.getActiveAddresses();

            // then
            assertNotNull(result);
            assertEquals(0, result.size());
        }
    }

    @Nested
    class RaceForSlotTen {

        @RepeatedTest(100)
        void shouldSucceedInRegisteringOnlyOneAddressGivenOneSlotRemainsEmpty() {
            // given
            var lb = initializeLoadBalancer(9);

            // when
            Callable<RegistrationResult> registerXCall = () -> lb.register("X");
            Callable<RegistrationResult> registerYCall = () -> lb.register("Y");

            // then
            List<RegistrationResult> results = null;
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var callables = List.of(registerXCall, registerYCall);
                results = executor.invokeAll(callables)
                        .stream()
                        .map(LoadBalancerTest.this::getFutureResult)
                        .toList();

            } catch (Exception e) {
                fail("test setup failure");
            }

            // then
            var partitioned = results
                    .stream()
                    .collect(Collectors.partitioningBy(RegistrationResult.SUCCESS::equals));

            var successful = partitioned.get(true);
            var failed = partitioned.get(false);

            assertEquals(1, successful.size());
            assertEquals(1, failed.size());
        }

        @RepeatedTest(100)
        void shouldSucceedInRegisteringOnlyOneAddressGivenTwoConcurrentRegistrationsWithTheSameAddress() {
            // given
            var lb = initializeLoadBalancer(5);

            // when
            Callable<RegistrationResult> registerXCall = () -> lb.register("X");

            // then
            List<RegistrationResult> results = null;
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var callables = List.of(registerXCall, registerXCall);
                results = executor.invokeAll(callables)
                        .stream()
                        .map(LoadBalancerTest.this::getFutureResult)
                        .toList();

            } catch (Exception e) {
                fail("test setup failure");
            }

            // then
            var partitioned = results
                    .stream()
                    .collect(Collectors.partitioningBy(RegistrationResult.SUCCESS::equals));

            var successful = partitioned.get(true);
            var failed = partitioned.get(false);

            assertEquals(1, successful.size());
            assertEquals(1, failed.size());
        }


    }

    @Nested
    class BuildTheRegistry {

        @Test
        void shouldReturnEmptySelectionGivenAddressListIsEmpty() {
            // given
            var lb = new LoadBalancer();

            // when
            var results = lb.select();

            // then
            assertTrue(results.isEmpty());

        }

        @Test
        void shouldReturnARandomSelectionGivenAddressListIsNotEmpty() {

        }

        @ParameterizedTest
        @NullAndEmptySource
        void shouldReturnFailedRegistrationResultGivenAddressIsNullOrBlank(String address) {
            // given
            var lb = new LoadBalancer();

            // when
            var registrationResult = lb.register(address);

            // then
            assertEquals(RegistrationResult.FAILURE, registrationResult);
        }

        @Test
        void shouldReturnSuccessfulRegistrationResultGivenLessThanTenAddressesPresent() {
            // given
            var lb = new LoadBalancer();

            // when
            var registrationResult = lb.register("A");

            // then
            assertEquals(RegistrationResult.SUCCESS, registrationResult);
        }

        @Test
        void shouldReturnFailedRegistrationResultGiven10AddressesAlreadyPresent() {
            // given
            var lb = initializeLoadBalancer(10);

            // when
            var registrationResult = lb.register("X");

            // then
            assertEquals(RegistrationResult.FAILURE, registrationResult);
        }

        @Test
        void shouldReturnFailedRegistrationResultGivenAddressAlreadyPresent() {
            // given
            var lb = new LoadBalancer();
            lb.register("A");

            // when
            var registrationResult = lb.register("A");

            // then
            assertEquals(RegistrationResult.FAILURE, registrationResult);
        }
    }

    private LoadBalancer initializeLoadBalancer(int numberOfAddresses) {
        var addresses = IntStream
                .rangeClosed(1, numberOfAddresses)
                .mapToObj(i -> String.format("address-%d", i))
                .map(String::toUpperCase)
                .toList();

        var loadBalancer = new LoadBalancer();
        addresses.forEach(loadBalancer::register);

        return loadBalancer;
    }

    private <T> T getFutureResult(Future<T> future) {
        return getFutureResult(future, 1, TimeUnit.SECONDS);
    }

    private <T> T getFutureResult(Future<T> future, int timeout, TimeUnit timeUnit) {
        try {
            return future.get(timeout, timeUnit);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}