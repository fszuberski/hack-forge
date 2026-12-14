package com.fszuberski.venueops.reservations;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class ReservationService {
    private final ReservationRepository reservations;
    private final SeatAssignments assignments;

    ReservationService(ReservationRepository reservations, SeatAssignments assignments) {
        this.reservations = reservations;
        this.assignments = assignments;
    }

    ReservationView details(String reference) {
        var reservation = reservations.require(reference);
        return new ReservationView(reservation.reference(), reservation.performance(),
                assignments.forReservation(reference));
    }

    public ReservationView move(String reference, MoveRequest request) {
        var reservation = reservations.require(reference);
        assignments.release(reference);
        try {
            for (int i = 0; i < reservation.partySize(); i++) {
                assignments.allocate(reservation, request.section(), request.firstSeat() + i);
            }
        } catch (DuplicateKeyException conflict) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seat unavailable");
        }
        return details(reference);
    }
}
