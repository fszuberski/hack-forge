package com.fszuberski.loadbalancer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class LoadBalancer {

    private static final Supplier<SelectionStrategy> DEFAULT_SELECTION_STRATEGY = SelectionStrategy.RANDOM;
    private static final int MAX_SIZE = 10;

    private final SelectionStrategy selectionStrategy;
    private final AtomicReference<List<String>> addresses;

    public LoadBalancer() {
        this(SelectionStrategy.RANDOM.get());
    }

    public LoadBalancer(SelectionStrategy selectionStrategy) {
        this.selectionStrategy = selectionStrategy != null ? selectionStrategy : DEFAULT_SELECTION_STRATEGY.get();
        this.addresses = new AtomicReference<>(List.of());
    }

    public RegistrationResult register(String address) {
        if (Objects.isNull(address) || address.isBlank()) {
            return RegistrationResult.FAILURE;
        }

        return atomicRegister(address);
    }

    public RegistrationResult deregister(String address) {
        if (Objects.isNull(address) || address.isBlank()) {
            return RegistrationResult.FAILURE;
        }

        return atomicDeregister(address);
    }

    public Optional<String> select() {
        return selectionStrategy.select(addresses.get());
    }

    public List<String> getActiveAddresses() {
        return addresses.get();
    }

    private RegistrationResult atomicRegister(String address) {
        while (true) {
            var currentAddresses = addresses.get();

            if (currentAddresses.size() >= MAX_SIZE) {
                return RegistrationResult.FAILURE;
            }

            if (currentAddresses.contains(address)) {
                return RegistrationResult.FAILURE;
            }

            List<String> newAddresses = new ArrayList<>(currentAddresses);
            newAddresses.add(address);

            if (addresses.compareAndSet(currentAddresses, List.copyOf(newAddresses))) {
                return RegistrationResult.SUCCESS;
            }
        }
    }

    private RegistrationResult atomicDeregister(String address) {
        while (true) {
            var currentAddresses = addresses.get();

            if (currentAddresses.isEmpty()) {
               return RegistrationResult.FAILURE;
            }

            if (!currentAddresses.contains(address)) {
                return RegistrationResult.FAILURE;
            }

            var newAddresses = currentAddresses
                    .stream()
                    .filter(existingAddress -> !Objects.equals(existingAddress, address))
                    .toList();

            if (addresses.compareAndSet(currentAddresses, newAddresses)) {
                return RegistrationResult.SUCCESS;
            }
        }
    }
}
