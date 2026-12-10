package com.fszuberski.cardholds;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Nested
    class Constructor {
        // todo
    }

    @Nested
    class Reserve {

        @Test
        void shouldAcceptAuthorizationGivenEnoughFundsInBalance() {
            // given
            var uuid = UUID.randomUUID();
            var card = new Card(100);

            // when
            var result = card.reserve(uuid, 70);

            // then
            assertEquals(Decision.ACCEPTED, result.decision());
            var expectedBalance = new Balance(100, 70, Map.of(uuid, 70L));
            assertEquals(expectedBalance, result.balance());
        }

        @Test
        void shouldDeclineAuthorizationGivenNotEnoughFundsInBalance() {
            // given
            var uuid1 = UUID.randomUUID();
            var uuid2 = UUID.randomUUID();
            var card = new Card(100);

            // and
            var result1 = card.reserve(uuid1, 70);
            assertEquals(Decision.ACCEPTED, result1.decision());
            var expectedBalance = new Balance(100, 70, Map.of(uuid1, 70L));
            assertEquals(expectedBalance, result1.balance());

            // when
            var result2 = card.reserve(uuid2, 40);

            // then
            assertEquals(Decision.DECLINED, result2.decision());
            assertEquals(expectedBalance, result2.balance());
        }
    }

    @Nested
    class Release {

        @Test
        void shouldReverseHoldGivenHoldExists() {
            // given
            var uuid = UUID.randomUUID();
            var card = new Card(100);

            // and
            var reserveResult = card.reserve(uuid, 70);
            assertEquals(Decision.ACCEPTED, reserveResult.decision());
            var expectedReserveBalance = new Balance(100, 70, Map.of(uuid, 70L));
            assertEquals(expectedReserveBalance, reserveResult.balance());

            // when
            var result = card.release(uuid);

            // then
            assertEquals(Decision.ACCEPTED, result.decision());
            var expectedBalance = new Balance(100, 0, Map.of());
            assertEquals(expectedBalance, result.balance());
        }

        @Test
        void shouldDeclineReverseGivenHoldGivenHoldWithIdDoesNotExist() {
            // given
            var card = new Card(100);

            // when
            var result = card.release(UUID.randomUUID());

            // then
            assertEquals(Decision.DECLINED, result.decision());
            var expectedBalance = new Balance(100, 0, Map.of());
            assertEquals(expectedBalance, result.balance());
        }
    }

}