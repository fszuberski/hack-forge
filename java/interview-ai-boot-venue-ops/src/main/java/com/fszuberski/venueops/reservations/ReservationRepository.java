package com.fszuberski.venueops.reservations;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
    default Reservation require(String reference) {
        return findById(reference).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
