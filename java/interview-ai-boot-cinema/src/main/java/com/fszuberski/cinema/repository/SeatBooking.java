package com.fszuberski.cinema.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "seat_booking")
public class SeatBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, nullable = false)
    private String reference;
    private String name;
    private String showCode;
    @Column(length = 50, nullable = false)
    private String showCodeSlug;
    private int seatRow;
    private int seatNumber;

    @Generated
    private LocalDateTime createdAt;

    protected SeatBooking() {}

    private SeatBooking(String reference, String name, String showCode, int seatRow, int seatNumber) {
        if (name.isBlank() || name.length() > 50 || showCode.length() > 50
                || !showCode.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new InvalidBookingException();
        }
        if (seatRow < 1 || seatRow > 12 || seatNumber < 1 || seatNumber > 20) {
            throw new InvalidBookingException();
        }
        this.reference = reference;
        this.name = name;
        this.showCode = showCode;
        this.showCodeSlug = showCode;
        this.seatRow = seatRow;
        this.seatNumber = seatNumber;
    }

    public static SeatBooking create(String reference, String name, String showCode, String seatRow, String seatNumber) {
        return new SeatBooking(reference, normalize(name), normalize(showCode),
                parseCoordinate(seatRow), parseCoordinate(seatNumber));
    }

    public String getReference() {
        return reference;
    }

    public String getName() {
        return name;
    }

    public String getShowCode() {
        return showCode;
    }

    public String getShowCodeSlug() {
        return showCodeSlug;
    }

    public int getSeatRow() {
        return seatRow;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.strip();
    }

    private static int parseCoordinate(String value) {
        var digits = normalize(value);
        if (!digits.matches("[0-9]+")) {
            throw new InvalidBookingException();
        }

        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException overflow) {
            throw new InvalidBookingException();
        }
    }
}
