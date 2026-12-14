package com.fszuberski.lockers.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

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

    @Generated
    private LocalDateTime createdAt;

    protected LockerRental() {}

    public LockerRental(String reference, String name, String station, int lockerNumber) {
        this.reference = reference;
        this.name = name;
        this.station = station;
        this.lockerNumber = lockerNumber;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
