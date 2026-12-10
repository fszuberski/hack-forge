package com.fszuberski.queue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class Queue {

    private AtomicReference<List<String>> queue;

    public Queue() {
        this.queue = new AtomicReference<>(new ArrayList<>());
    }

    public List<String> take() {
        return take(1);
    }

    public List<String> take(int elements) {

        while (true) {
            var before = queue.get();

            if (before.isEmpty()) {
                return List.copyOf(before);
            }

            var numberOfElementsToTake = Math.min(elements, before.size());
            var result = List.copyOf(before.subList(0, numberOfElementsToTake));

            var after = before.subList(numberOfElementsToTake, before.size());

            if (queue.compareAndSet(before, after)) {
                return List.copyOf(result);
            }
        }
    }

    public List<String> append(String value) {

        if (value == null || value.isBlank()) {
            return List.copyOf(queue.get());
        }

        while (true) {
            var before = queue.get();

            var after = new ArrayList<>(before);
            after.add(value);

            if (queue.compareAndSet(before, after)) {
                return List.copyOf(after);
            }
        }

    }

}
