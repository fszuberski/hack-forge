package com.fszuberski.roombooking;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class StayTest {

    @Nested
    class Constructor {

        @Test
        void shouldThrowGivenInIsNull() {
            var now = LocalDate.now();
            assertThrows(IllegalArgumentException.class, () -> new Stay(null, now));
        }

        @Test
        void shouldThrowGivenOutIsNull() {
            var now = LocalDate.now();
            assertThrows(IllegalArgumentException.class, () -> new Stay(now, null));
        }

        @Test
        void shouldThrowExceptionGivenInAndOutAreEqual() {
            var now = LocalDate.now();
            assertThrows(IllegalArgumentException.class, () -> new Stay(now, now));
        }

        @Test
        void shouldThrowExceptionGivenOutBeforeIn() {
            var now = LocalDate.now();
            assertThrows(IllegalArgumentException.class, () -> new Stay(now.plusDays(2), now));
        }

        @Test
        void shouldInstantiate() {
            var in = LocalDate.now();
            var out = in.plusDays(2);

            var result = new Stay(in, out);

            assertNotNull(result);
            assertEquals(in, result.in());
            assertEquals(out, result.out());
        }
    }

}