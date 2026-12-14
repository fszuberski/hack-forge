package com.fszuberski.cinema.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatBookingRepository extends JpaRepository<SeatBooking, Long> {
    Optional<SeatBooking> findByReference(String reference);
    Optional<SeatBooking> findFirstByReferenceStartingWith(String prefix);
}
