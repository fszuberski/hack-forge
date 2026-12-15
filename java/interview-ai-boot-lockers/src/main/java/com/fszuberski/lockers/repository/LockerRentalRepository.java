package com.fszuberski.lockers.repository;

import com.fszuberski.lockers.InvalidBookingException;
import com.fszuberski.lockers.LockerAlreadyOccupiedException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LockerRentalRepository extends JpaRepository<LockerRental, Long> {
    Optional<LockerRental> findByReference(String reference);

    default LockerRental reserve(LockerRental rental) {
        try {
            return saveAndFlush(rental);
        } catch (DataIntegrityViolationException failure) {
            if (failure.getCause() instanceof ConstraintViolationException violation
                    && violation.getErrorCode() == 1062
                    && isAllocationConstraint(violation.getConstraintName())) {
                throw new LockerAlreadyOccupiedException(failure);
            }
            throw new InvalidBookingException(failure);
        }
    }

    private static boolean isAllocationConstraint(String name) {
        return "uq_allocation".equals(name) || "locker_rental.uq_allocation".equals(name);
    }
}
