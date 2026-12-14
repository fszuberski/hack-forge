package com.fszuberski.lockers.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LockerRentalRepository extends JpaRepository<LockerRental, Long> {
    Optional<LockerRental> findByReference(String reference);
}
