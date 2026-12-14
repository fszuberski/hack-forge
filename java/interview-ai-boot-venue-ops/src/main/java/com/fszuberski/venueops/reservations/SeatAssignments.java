package com.fszuberski.venueops.reservations;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SeatAssignments {
    private final JdbcClient db;

    public SeatAssignments(JdbcClient db) {
        this.db = db;
    }

    public List<Seat> forReservation(String reference) {
        return db.sql("""
                SELECT section_code, seat_number FROM seat_assignment
                WHERE reference = ? ORDER BY section_code, seat_number
                """).param(reference).query(Seat.class).list();
    }

    void release(String reference) {
        db.sql("DELETE FROM seat_assignment WHERE reference = ?").param(reference).update();
    }

    void allocate(Reservation reservation, String section, int number) {
        db.sql("""
                INSERT INTO seat_assignment(performance, section_code, seat_number, reference)
                VALUES (?, ?, ?, ?)
                """).params(reservation.performance(), section, number, reservation.reference()).update();
    }
}
