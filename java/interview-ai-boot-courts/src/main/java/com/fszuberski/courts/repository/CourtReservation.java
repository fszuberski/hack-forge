package com.fszuberski.courts.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "court_reservation")
public class CourtReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, nullable = false)
    private String reference;
    private String name;
    private String court;
    private LocalDate playDate;
    private int startMinute;
    private int endMinute;

    @Generated
    private LocalDateTime createdAt;

    protected CourtReservation() {}

    public CourtReservation(String reference, String name, String court, LocalDate playDate, int startMinute, int endMinute) {
        this.reference = reference;
        this.name = name;
        this.court = court;
        this.playDate = playDate;
        this.startMinute = startMinute;
        this.endMinute = endMinute;
    }

    public String getReference() {
        return reference;
    }

    public String getName() {
        return name;
    }

    public String getCourt() {
        return court;
    }

    public LocalDate getPlayDate() {
        return playDate;
    }

    public int getStartMinute() {
        return startMinute;
    }

    public int getEndMinute() {
        return endMinute;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
