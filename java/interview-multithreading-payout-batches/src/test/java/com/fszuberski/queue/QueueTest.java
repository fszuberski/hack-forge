package com.fszuberski.queue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class QueueTest {

    @Nested
    class Constructor {
        // todo
    }

    @Nested
    class Take {

        @Test
        void shouldReturnEmptyListGivenQueueIsEmpty() {
            // given
            var queue = new Queue();

            // when
            var result = queue.take();

            // then
            assertTrue(result.isEmpty());
        }

        @Test
        void shouldReturnValuesInInsertionOrder() {
            // given
            var queue = new Queue();

            // and
            queue.append("A");
            var appendResult = queue.append("B");

            assertEquals(2, appendResult.size());
            assertEquals("A", appendResult.getFirst());
            assertEquals("B", appendResult.get(1));

            // when
            var takeResult1 = queue.take();
            var takeResult2 = queue.take();

            // then
            assertEquals(1, takeResult1.size());
            assertEquals("A", takeResult1.getFirst());

            assertEquals(1, takeResult2.size());
            assertEquals("B", takeResult2.getFirst());
        }

        @Test
        void shouldReturnABatchOfElements() {
            // given
            var queue = new Queue();

            // and
            queue.append("A");
            queue.append("B");
            var appendResult = queue.append("C");

            assertEquals(3, appendResult.size());
            assertEquals("A", appendResult.getFirst());
            assertEquals("B", appendResult.get(1));
            assertEquals("C", appendResult.get(2));

            // when
            var takeResult1 = queue.take(2);
            var takeResult2 = queue.take(2);

            // then
            assertEquals(2, takeResult1.size());
            assertEquals("A", takeResult1.getFirst());
            assertEquals("B", takeResult1.get(1));

            assertEquals(1, takeResult2.size());
            assertEquals("C", takeResult2.getFirst());
        }

        @RepeatedTest(100)
        void shouldReturnBatchesInOrderGivenMultipleCompetingThreads() {
            // given
            var queue = new Queue();

            // and
            queue.append("A");
            queue.append("B");
            queue.append("C");
            var appendResult = queue.append("D");

            assertEquals(4, appendResult.size());
            assertEquals("A", appendResult.getFirst());
            assertEquals("B", appendResult.get(1));
            assertEquals("C", appendResult.get(2));
            assertEquals("D", appendResult.get(3));

            // when
            Callable<List<String>> takeCallable = () -> queue.take(2);
            Future<List<String>> takeResult1Future;
            Future<List<String>> takeResult2Future;
            List<String> takeResult1;
            List<String> takeResult2;
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                takeResult1Future = executor.submit(takeCallable);
                takeResult2Future = executor.submit(takeCallable);

                takeResult1 = takeResult1Future.get(1, TimeUnit.SECONDS);
                takeResult2 = takeResult2Future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                fail("test setup failure");
                return;
            }

            // then
            var expected = Set.of(List.of("A", "B"), List.of("C", "D"));
            var result = Set.of(takeResult1, takeResult2);

            assertEquals(expected, result);
        }
    }

    @Nested
    class Append {

        @ParameterizedTest
        @NullAndEmptySource
        void shouldNotAppendGivenInputNullOrEmpty(String input) {
            // given
            var queue = new Queue();

            // when
            var result = queue.append(input);

            // then
            assertEquals(0, result.size());
        }

        @Test
        void shouldAppendToTheEndOfTheQueue() {
            // given
            var queue = new Queue();

            // when
            var result1 = queue.append("A");
            var result2 = queue.append("B");

            // then
            assertEquals(1, result1.size());
            assertEquals("A", result1.getFirst());

            // and

            assertEquals(2, result2.size());
            assertEquals("A", result2.getFirst());
            assertEquals("B", result2.get(1));
        }
    }
}