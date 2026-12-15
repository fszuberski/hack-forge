package com.fszuberski.lockers.repository;

import com.fszuberski.lockers.RentalState;
import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "locker_rental")
public class LockerRental {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, nullable = false)
    private String reference;
    private String name;
    private String station;
    private int lockerNumber;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 9, nullable = false)
    private RentalState state;

    @Generated
    private LocalDateTime createdAt;

    protected LockerRental() {
    }

    public LockerRental(String reference, String name, String station, int lockerNumber) {
        this.reference = reference;
        this.name = name;
        this.station = station;
        this.lockerNumber = lockerNumber;
        this.state = RentalState.ACTIVE;
    }

    public String getReference() {
        return reference;
    }

    public String getName() {
        return name;
    }

    public String getStation() {
        return station;
    }

    public int getLockerNumber() {
        return lockerNumber;
    }

    public RentalState getState() {
        return state;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
