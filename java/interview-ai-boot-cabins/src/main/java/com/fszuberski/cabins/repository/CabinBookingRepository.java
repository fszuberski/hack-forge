package com.fszuberski.cabins.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabinBookingRepository extends JpaRepository<CabinBooking, Long> {
    Optional<CabinBooking> findByReference(String reference);
    List<CabinBooking> findBySailingAndDeck(String sailing, int deck);
}
