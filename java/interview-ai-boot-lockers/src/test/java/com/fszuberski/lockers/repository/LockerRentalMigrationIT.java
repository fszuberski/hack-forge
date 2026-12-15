package com.fszuberski.lockers.repository;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class LockerRentalMigrationIT {
    private static final JdbcTemplate MIGRATED_DB = mysqlDatabase("lockers_migration");

    @BeforeAll
    static void migrateEmptyDatabase() {
        Flyway.configure().dataSource(MIGRATED_DB.getDataSource()).load().migrate();
    }

    @Nested
    class State {
        @ParameterizedTest
        @CsvSource(value = {"NULL, 1048", "'', 3819", "active, 3819", "'ACTIVE ', 3819", "1, 3819", "UNKNOWN, 3819"},
                nullValues = "NULL")
        void shouldRejectStateGivenItIsNotAnEnumName(String state, int errorCode) {
            // given: an available locker and an invalid state value
            var reference = randomReference();
            var station = "north-" + reference;

            // when/then: MySQL rejects the explicit value at the state constraint
            assertThatThrownBy(() -> MIGRATED_DB.update("""
                    INSERT INTO locker_rental(reference, name, station, locker_number, state)
                    VALUES (?, 'Ada', ?, 1, ?)
                    """, reference, station, state))
                    .rootCause()
                    .isInstanceOfSatisfying(SQLException.class, failure -> assertThat(failure.getErrorCode()).isEqualTo(errorCode));
        }

        @Test
        void shouldPreserveActiveReceiptGivenUpgradeFromV2() {
            // given: a receipt stored before the state column existed
            var db = mysqlDatabase("lockers_upgrade");
            Flyway.configure().dataSource(db.getDataSource()).target("2").load().migrate();
            var reference = randomReference();
            insertRental(db, reference, "north", 4);
            var original = rentalRow(db, reference);

            // when: Flyway upgrades the populated schema
            Flyway.configure().dataSource(db.getDataSource()).load().migrate();

            // then: the same receipt retains every original field and starts active
            assertThat(rentalRow(db, reference)).containsAllEntriesOf(original).containsEntry("state", "ACTIVE");
        }

        @Test
        void shouldDefaultToActiveGivenInsertOmitsState() {
            // given: a free locker in the migrated schema
            var reference = randomReference();

            // when: the old application inserts a rental without specifying a state
            insertRental(MIGRATED_DB, reference, "north", 5);

            // then: MySQL stores the enum name for an active rental
            assertThat(rentalRow(MIGRATED_DB, reference)).containsEntry("state", "ACTIVE");
        }
    }

    @Nested
    class Allocation {
        @Test
        void shouldRejectSecondRentalGivenLockerIsActive() {
            // given: a locker that already has an active rental
            var originalReference = randomReference();
            insertRental(MIGRATED_DB, originalReference, "east", 4);
            var competingReference = randomReference();

            // when/then: a different receipt for the same locker hits uq_allocation
            assertThatThrownBy(() -> insertRental(MIGRATED_DB, competingReference, "east", 4))
                    .isInstanceOf(DuplicateKeyException.class)
                    .hasMessageContaining("uq_allocation");
        }

        @Test
        void shouldKeepBothCollectedReceiptsGivenLockerIsReused() {
            // given: the first rental ended and a new rental occupies the same locker
            var firstReference = randomReference();
            var secondReference = randomReference();
            insertRental(MIGRATED_DB, firstReference, "west", 4);
            markCollected(firstReference);
            insertRental(MIGRATED_DB, secondReference, "west", 4);
            assertThat(rentalRow(MIGRATED_DB, secondReference)).containsEntry("state", "ACTIVE");

            // when: the second rental is collected
            markCollected(secondReference);

            // then: both collected rows coexist for the same station and locker
            assertThat(MIGRATED_DB.queryForList("""
                    SELECT reference, state FROM locker_rental WHERE station = 'west' AND locker_number = 4
                    """))
                    .extracting(row -> row.get("reference"), row -> row.get("state"))
                    .containsExactlyInAnyOrder(tuple(firstReference, "COLLECTED"), tuple(secondReference, "COLLECTED"));
        }
    }

    private static JdbcTemplate mysqlDatabase(String name) {
        return new JdbcTemplate(new DriverManagerDataSource("jdbc:tc:mysql:8.4:///" + name + "?TC_DAEMON=true"));
    }

    private static void insertRental(JdbcTemplate db, String reference, String station, int lockerNumber) {
        db.update("""
                INSERT INTO locker_rental(reference, name, station, locker_number) VALUES (?, 'Ada', ?, ?)
                """, reference, station, lockerNumber);
    }

    private static Map<String, Object> rentalRow(JdbcTemplate db, String reference) {
        return db.queryForMap("SELECT * FROM locker_rental WHERE reference = ?", reference);
    }

    private static void markCollected(String reference) {
        MIGRATED_DB.update("UPDATE locker_rental SET state = 'COLLECTED' WHERE reference = ?", reference);
    }

    private static String randomReference() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
