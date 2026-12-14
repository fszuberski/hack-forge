package com.fszuberski.workshops.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "enrolment")
public class Enrolment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, nullable = false)
    private String reference;
    private String name;
    private String workshop;
    private String memberCode;
    private int seats;

    @Generated
    private LocalDateTime createdAt;

    protected Enrolment() {}

    public Enrolment(String reference, String name, String workshop, String memberCode, int seats) {
        this.reference = reference;
        this.name = name;
        this.workshop = workshop;
        this.memberCode = memberCode;
        this.seats = seats;
    }

    public String getReference() {
        return reference;
    }

    public String getName() {
        return name;
    }

    public String getWorkshop() {
        return workshop;
    }

    public String getMemberCode() {
        return memberCode;
    }

    public int getSeats() {
        return seats;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
