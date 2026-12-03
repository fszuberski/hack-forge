package com.fszuberski.roombooking;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class HotelRoomTest {

    @Test
    void shouldDeclineGivenNullStay() {
        // given
        var room = new HotelRoom();

        // when
        var result = room.book(UUID.randomUUID(), null);

        // then
        assertEquals(Decision.DECLINED, result);

    }

    @Test
    void shouldAcceptStayGivenCalendarIsEmpty() {
        // given
        var room = new HotelRoom();

        // when
        var now = LocalDate.now();
        var stay = new Stay(now, now.plusDays(2));
        var result = room.book(UUID.randomUUID(), stay);

        // then
        assertEquals(Decision.ACCEPTED, result);
    }

    @Test
    void shouldAcceptStayGivenCalendarContainsNonConflictingStays() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();
        var nonConflictingStay = new Stay(now.plusDays(2), now.plusDays(4));
        room.book(UUID.randomUUID(), nonConflictingStay);

        // when
        var stay = new Stay(now, now.plusDays(2));
        var result = room.book(UUID.randomUUID(), stay);

        // then
        assertEquals(Decision.ACCEPTED, result);
    }

    @Test
    void shouldDeclineStayGivenCalendarContainsConflictingStays() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();
        var conflictingStay = new Stay(now.plusDays(1), now.plusDays(3));
        room.book(UUID.randomUUID(), conflictingStay);

        // when
        var stay = new Stay(now, now.plusDays(2));
        var result = room.book(UUID.randomUUID(), stay);

        // then
        assertEquals(Decision.DECLINED, result);
    }

    @RepeatedTest(100)
    void shouldAcceptOnceStayGivenMultipleConflictingStaysOnEmptyCalendar() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();
        // and: conflicting stays
        var stay1 = new Stay(now.plusDays(1), now.plusDays(7));
        var stay2 = new Stay(now.plusDays(2), now.plusDays(5));
        var stay3 = new Stay(now.plusDays(4), now.plusDays(8));

        // when
        Callable<Decision> callable1 = () -> room.book(UUID.randomUUID(), stay1);
        Callable<Decision> callable2 = () -> room.book(UUID.randomUUID(), stay2);
        Callable<Decision> callable3 = () -> room.book(UUID.randomUUID(), stay3);
        var callables = List.of(callable1, callable2, callable3);

        List<Decision> results = List.of();
        try (var executors = Executors.newVirtualThreadPerTaskExecutor()) {
            results = executors.invokeAll(callables)
                    .stream()
                    .map(this::getFuture)
                    .toList();
        } catch (Exception e) {
            fail("test setup failure", e);
        }

        // then
        var group = results.stream().collect(Collectors.groupingBy(Function.identity()));

        var accepted = group.get(Decision.ACCEPTED);
        var declined = group.get(Decision.DECLINED);
        assertEquals(1, accepted.size());
        assertEquals(2, declined.size());
    }

    @Test
    void shouldDeclineGivenCalendarDoesNotContainBookingWithId() {
        // given
        var room = new HotelRoom();

        // when
        var result = room.cancel(UUID.randomUUID());

        // then
        assertEquals(Decision.DECLINED, result);
    }

    @RepeatedTest(100)
    void shouldAcceptOneCancellationGivenMultipleCancellationsWithTheSameId() {
        // given
        var id = UUID.randomUUID();
        var room = new HotelRoom();
        var now = LocalDate.now();

        // and
        var stay = new Stay(now, now.plusDays(7));
        room.book(id, stay);

        // when
        Callable<Decision> callable = () -> room.cancel(id);
        var callables = List.of(callable, callable, callable, callable, callable);

        List<Decision> results = List.of();
        try (var executors = Executors.newVirtualThreadPerTaskExecutor()) {
            results = executors.invokeAll(callables)
                    .stream()
                    .map(this::getFuture)
                    .toList();
        } catch (Exception e) {
            fail("test setup failure", e);
        }

        // then
        var group = results.stream().collect(Collectors.groupingBy(Function.identity()));

        var accepted = group.get(Decision.ACCEPTED);
        var declined = group.get(Decision.DECLINED);
        assertEquals(1, accepted.size());
        assertEquals(4, declined.size());
    }


    @Test
    void shouldDeclineMoveGivenNullStayId() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();

        // when
        var result = room.move(null, new Stay(now.plusDays(1), now.plusDays(3)));

        // then
        assertEquals(Decision.DECLINED, result);
    }

    @Test
    void shouldDeclineMoveGivenNonExistingStayId() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();

        // when
        var result = room.move(UUID.randomUUID(), new Stay(now.plusDays(1), now.plusDays(3)));

        // then
        assertEquals(Decision.DECLINED, result);
    }

    @Test
    void shouldDeclineMoveGivenNullStay() {
        // given
        var room = new HotelRoom();

        // when
        var result = room.move(UUID.randomUUID(), null);

        // then
        assertEquals(Decision.DECLINED, result);
    }

    @Test
    void shouldAcceptMoveGivenAnotherFreeStayDate() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();

        // and
        var existingStayId = UUID.randomUUID();
        var existingStay = new Stay(now.plusDays(1), now.plusDays(5));
        var existingStayResult = room.book(existingStayId, existingStay);
        assertEquals(Decision.ACCEPTED, existingStayResult);

        // when
        var updatedStay = new Stay(now.plusDays(10), now.plusDays(15));
        var result = room.move(existingStayId, updatedStay);

        // then
        assertEquals(Decision.ACCEPTED, result);
    }

    @Test
    void shouldAcceptMoveGivenOverlapWithCurrentSelfDates() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();

        // and
        var existingStayId = UUID.randomUUID();
        var existingStay = new Stay(now.plusDays(1), now.plusDays(5));
        var existingStayResult = room.book(existingStayId, existingStay);
        assertEquals(Decision.ACCEPTED, existingStayResult);

        // when
        var updatedStay = new Stay(now.plusDays(3), now.plusDays(6));
        var result = room.move(existingStayId, updatedStay);

        // then
        assertEquals(Decision.ACCEPTED, result);
    }

    @Test
    void shouldDeclineMoveGivenOverlapWithAnotherStay() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();

        // and
        var existingStay1Id = UUID.randomUUID();
        var existingStay1 = new Stay(now.plusDays(1), now.plusDays(5));
        var existingStay1Result = room.book(existingStay1Id, existingStay1);
        assertEquals(Decision.ACCEPTED, existingStay1Result);

        // and: another stay
        var existingStay2Id = UUID.randomUUID();
        var existingStay2 = new Stay(now.plusDays(10), now.plusDays(15));
        var existingStay2Result = room.book(existingStay2Id, existingStay2);
        assertEquals(Decision.ACCEPTED, existingStay2Result);

        // when
        var updatedStay = new Stay(now.plusDays(8), now.plusDays(12));
        var result = room.move(existingStay1Id, updatedStay);

        // then
        assertEquals(Decision.DECLINED, result);
    }

    @RepeatedTest(100)
    void shouldAcceptOneOperationGivenMoveAndBookDateClashes() {
        // given
        var room = new HotelRoom();
        var now = LocalDate.now();

        // and: existing stays
        var existingStay1Id = UUID.randomUUID();
        var existingStay1 = new Stay(now.plusDays(15), now.plusDays(20));

        var existingStayResult1 = room.book(existingStay1Id, existingStay1);
        assertEquals(Decision.ACCEPTED, existingStayResult1, "test setup failure");

        // and: new conflicting stays
        var newStay1 = new Stay(now.plusDays(1), now.plusDays(7));
        var newStay2 = new Stay(now.plusDays(2), now.plusDays(5));
        var newStay3 = new Stay(now.plusDays(1), now.plusDays(8));

        // when
        Callable<Decision> moveCallable1 = () -> room.move(existingStay1Id, new Stay(now.plusDays(3), now.plusDays(9)));
        Callable<Decision> bookCallable1 = () -> room.book(UUID.randomUUID(), newStay1);
        Callable<Decision> bookCallable2 = () -> room.book(UUID.randomUUID(), newStay2);
        Callable<Decision> bookCallable3 = () -> room.book(UUID.randomUUID(), newStay3);
        var callables = List.of(moveCallable1, bookCallable1, bookCallable2, bookCallable3);

        List<Decision> results = List.of();
        try (var executors = Executors.newVirtualThreadPerTaskExecutor()) {
            results = executors.invokeAll(callables)
                    .stream()
                    .map(this::getFuture)
                    .toList();
        } catch (Exception e) {
            fail("test setup failure", e);
        }

        // then
        var group = results.stream().collect(Collectors.groupingBy(Function.identity()));

        var accepted = group.get(Decision.ACCEPTED);
        var declined = group.get(Decision.DECLINED);
        assertEquals(1, accepted.size());
        assertEquals(3, declined.size());
    }

    private <T> T getFuture(Future<T> future) {
        try {
            return future.get(1, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }
}