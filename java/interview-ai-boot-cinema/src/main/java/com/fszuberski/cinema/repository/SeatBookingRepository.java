package com.fszuberski.cinema.repository;

import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatBookingRepository extends JpaRepository<SeatBooking, Long> {
    Optional<SeatBooking> findByReference(String reference);
    Optional<SeatBooking> findFirstByReferenceStartingWith(String prefix);

    default SeatBooking reserve(SeatBooking booking) {
        try {
            return saveAndFlush(booking);
        } catch (DataIntegrityViolationException failure) {
            if (failure.getCause() instanceof ConstraintViolationException violation
                    && violation.getErrorCode() == 1062
                    && isAllocationConstraint(violation.getConstraintName())) {
                throw new SeatAlreadyBookedException(failure);
            }
            throw failure;
        }
    }

    private static boolean isAllocationConstraint(String name) {
        return "seat_booking.uq_show_seat".equals(name) || "uq_show_seat".equals(name);
    }
}
