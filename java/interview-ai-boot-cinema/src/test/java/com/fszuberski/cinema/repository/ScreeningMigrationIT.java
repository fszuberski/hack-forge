package com.fszuberski.cinema.repository;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ResourceLock("cinema-v2-upgrade")
class ScreeningMigrationIT {
    private static final String ORIGINAL_COLUMNS = """
            SELECT id, reference, name, show_code, seat_row, seat_number, created_at FROM seat_booking ORDER BY id
            """;
    private final DriverManagerDataSource source =
            new DriverManagerDataSource("jdbc:tc:mysql:8.4:///upgrade?TC_DAEMON=true");
    private final JdbcTemplate db = new JdbcTemplate(source);
    private final Flyway upgrade = Flyway.configure()
            .dataSource(source)
            .load();

    @BeforeEach
    void startAtV2() {
        var baseline = Flyway.configure()
                .dataSource(source)
                .cleanDisabled(false)
                .target("2")
                .load();
        baseline.clean();
        baseline.migrate();
    }

    @Nested
    class Backfill {
        @ParameterizedTest
        @CsvSource({"noon,noon", "NOON,noon", "' Evening Show ',evening-show", "late_show,late-show",
                "late--show,late-show", "-morning-,morning", "Matinée,matinee", "Straße,strasse"})
        void shouldPreserveOriginalsGivenRepeatedShow(String show, String slug) {
            // given: two V2 bookings for the exact same screening
            insert(show, 1);
            insert(show, 2);
            var before = db.queryForList(ORIGINAL_COLUMNS);

            // when: V3 derives a screening key
            upgrade.migrate();

            // then: only the new column changes the stored representation
            assertThat(db.queryForList(ORIGINAL_COLUMNS))
                    .isEqualTo(before);
            assertThat(db.queryForList("SELECT show_code_slug FROM seat_booking", String.class))
                    .containsExactly(slug, slug);
        }

        @ParameterizedTest
        @CsvSource({"Evening Show,evening-show", "NOON,noon", "Matinée,matinee", "late_show,late-show",
                "'noon ',noon", "!!!,noon", "'   ',noon", "ßßßßßßßßßßßßßßßßßßßßßßßßßß,noon"})
        void shouldLeaveV2IntactGivenUnsafeMapping(String first, String second) {
            // given: distinct seats whose show codes collide or cannot fit a valid slug
            insert(first, 1);
            insert(second, 2);
            var before = db.queryForList(ORIGINAL_COLUMNS);
            var schema = db.queryForMap("SHOW CREATE TABLE seat_booking");

            // when/then: migration fails before changing the booking table
            assertThatThrownBy(upgrade::migrate)
                    .isInstanceOf(FlywayException.class);
            assertThat(db.queryForMap("SHOW CREATE TABLE seat_booking"))
                    .isEqualTo(schema);
            assertThat(db.queryForList(ORIGINAL_COLUMNS))
                    .isEqualTo(before);
        }
    }

    @Test
    void shouldEnforceCanonicalAllocationGivenEmptyV2() {
        // given: no historical bookings
        // when: the empty table is upgraded
        upgrade.migrate();

        // then: MySQL requires a bounded slug and replaces the old allocation index
        assertThat(db.queryForObject("""
                SELECT CONCAT(column_type, ':', is_nullable) FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = 'seat_booking' AND column_name = 'show_code_slug'
                """, String.class))
                .isEqualTo("varchar(50):NO");
        assertThat(db.queryForList("""
                SELECT CONCAT(index_name, ':', GROUP_CONCAT(column_name ORDER BY seq_in_index))
                FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'seat_booking'
                AND index_name IN ('uq_allocation', 'uq_show_seat') AND non_unique = 0 GROUP BY index_name
                """, String.class))
                .containsExactly("uq_show_seat:show_code_slug,seat_row,seat_number");
        var insert = """
                INSERT INTO seat_booking(reference, name, show_code, show_code_slug, seat_row, seat_number)
                VALUES (?, 'Ada', ?, 'noon', 3, 8)
                """;
        db.update(insert, "original", "NOON");
        assertThatThrownBy(() -> db.update(insert, "duplicate", "noon"))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uq_show_seat");
    }

    private void insert(String show, int seat) {
        db.update("""
                INSERT INTO seat_booking(reference, name, show_code, seat_row, seat_number)
                VALUES (?, 'Ada', ?, 3, ?)
                """, "booking-" + seat, show, seat);
    }
}
