package com.fszuberski.cinema.repository;

import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class SeatBookingTest {
    private String reference;

    @BeforeEach
    void createReference() {
        reference = UUID.randomUUID().toString().replace("-", "");
    }

    @Nested
    class Create {
        @ParameterizedTest
        @MethodSource("validDetails")
        void shouldKeepTrimmedDetailsGivenValidText(String name, String show, String expectedName, String expectedShow) {
            // given: customer details within the limits after trimming
            // when: a booking is created for the supplied reference
            var booking = SeatBooking.create(reference, name, show, "3", "8");

            // then: only surrounding whitespace is removed
            assertThat(booking.getReference()).isEqualTo(reference);
            assertThat(booking.getName()).isEqualTo(expectedName);
            assertThat(booking.getShowCode()).isEqualTo(expectedShow);
            assertThat(booking.getSeatRow()).isEqualTo(3);
            assertThat(booking.getSeatNumber()).isEqualTo(8);
        }

        @ParameterizedTest
        @MethodSource("invalidDetails")
        void shouldRejectBookingGivenInvalidNameOrShowCode(String name, String show) {
            // given: one missing, blank, oversized or noncanonical detail for a valid seat
            // when/then: no booking can be created with that detail
            assertThatThrownBy(() -> SeatBooking.create(reference, name, show, "3", "8"))
                    .isInstanceOf(InvalidBookingException.class);
        }

        @ParameterizedTest
        @CsvSource({"1,8,1,8", "12,8,12,8", "3,1,3,1", "3,20,3,20",
                "03,08,3,8", "' 3 ',' 8 ',3,8", "' 03 ',' 08 ',3,8"})
        void shouldUseNumericCoordinatesGivenValidSeat(String row, String seat, int expectedRow, int expectedSeat) {
            // given: in-range coordinates, possibly padded with whitespace or zeros
            // when: a booking is created from the submitted text
            var booking = SeatBooking.create(reference, "Ada", "noon", row, seat);

            // then: the allocation uses the corresponding integers
            assertThat(booking.getSeatRow()).isEqualTo(expectedRow);
            assertThat(booking.getSeatNumber()).isEqualTo(expectedSeat);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"0", "13", "-3", "+3", "3.5", "abc", "   ", "３", "2147483648"})
        void shouldRejectBookingGivenInvalidRow(String row) {
            // given: only the row is missing, malformed or out of range
            // when/then: the booking is rejected as invalid
            assertThatThrownBy(() -> SeatBooking.create(reference, "Ada", "noon", row, "8"))
                    .isInstanceOf(InvalidBookingException.class);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"0", "21", "-8", "+8", "8.5", "xyz", "   ", "８", "2147483648"})
        void shouldRejectBookingGivenInvalidSeatNumber(String seat) {
            // given: only the seat number is missing, malformed or out of range
            // when/then: the booking is rejected as invalid
            assertThatThrownBy(() -> SeatBooking.create(reference, "Ada", "noon", "3", seat))
                    .isInstanceOf(InvalidBookingException.class);
        }

        static Stream<Arguments> validDetails() {
            var limit = "a".repeat(50);
            return Stream.of(
                    arguments("Ada", "noon", "Ada", "noon"),
                    arguments(" Ada ", "noon", "Ada", "noon"),
                    arguments(" " + limit + " ", "noon", limit, "noon"),
                    arguments("Ada", "matinee", "Ada", "matinee"),
                    arguments("Ada", " matinee ", "Ada", "matinee"),
                    arguments("Ada", " " + limit + " ", "Ada", limit),
                    arguments("Ada", "screen-2", "Ada", "screen-2"),
                    arguments("Ada", "123", "Ada", "123"),
                    arguments("Ada", " noon ", "Ada", "noon"));
        }

        static Stream<Arguments> invalidDetails() {
            var invalidText = Stream.of(null, "", "   ", "a".repeat(51))
                    .flatMap(value -> Stream.of(arguments(value, "noon"), arguments("Ada", value)));
            var invalidSlugs = Stream.of("NOON", "evening show", "late_show", "-a", "a-", "a--b", "matinée")
                    .map(show -> arguments("Ada", show));
            return Stream.concat(invalidText, invalidSlugs);
        }
    }
}
