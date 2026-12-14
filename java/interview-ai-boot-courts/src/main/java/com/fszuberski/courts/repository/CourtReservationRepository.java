package com.fszuberski.courts.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourtReservationRepository extends JpaRepository<CourtReservation, Long> {
    Optional<CourtReservation> findByReference(String reference);
}
