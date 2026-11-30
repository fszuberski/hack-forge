package com.fszuberski.loadbalancer;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static java.util.concurrent.ThreadLocalRandom.current;

public sealed interface SelectionStrategy permits SelectionStrategy.Random, SelectionStrategy.RoundRobin {

    Supplier<SelectionStrategy> RANDOM = Random::new;
    Supplier<SelectionStrategy> ROUND_ROBIN = RoundRobin::new;

    Optional<String> select(List<String> list);

    final class Random implements SelectionStrategy {

        private Random() {

        }

        @Override
        public Optional<String> select(List<String> list) {
            if (list.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(
                    list.get(current().nextInt(list.size()))
            );
        }
    }

    final class RoundRobin implements SelectionStrategy {

        private final AtomicInteger counter;

        public RoundRobin() {
            this.counter = new AtomicInteger(0);
        }

        @Override
        public Optional<String> select(List<String> list) {
            if (list == null || list.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(list.get(counter.getAndIncrement() % list.size()));
        }
    }
}
