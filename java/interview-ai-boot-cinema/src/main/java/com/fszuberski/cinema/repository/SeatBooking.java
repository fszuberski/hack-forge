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
    private int seatRow;
    private int seatNumber;

    @Generated
    private LocalDateTime createdAt;

    protected SeatBooking() {}

    public SeatBooking(String reference, String name, String showCode, int seatRow, int seatNumber) {
        this.reference = reference;
        this.name = name;
        this.showCode = showCode;
        this.seatRow = seatRow;
        this.seatNumber = seatNumber;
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

    public int getSeatRow() {
        return seatRow;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
