package com.fszuberski.cabins.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.Generated;

@Entity
@Table(name = "cabin_booking")
public class CabinBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, nullable = false)
    private String reference;
    private String name;
    private String sailing;
    private int deck;
    private int cabin;

    @Generated
    private LocalDateTime createdAt;

    protected CabinBooking() {}

    public CabinBooking(String reference, String name, String sailing, int deck, int cabin) {
        this.reference = reference;
        this.name = name;
        this.sailing = sailing;
        this.deck = deck;
        this.cabin = cabin;
    }

    public String getReference() {
        return reference;
    }

    public String getName() {
        return name;
    }

    public String getSailing() {
        return sailing;
    }

    public int getDeck() {
        return deck;
    }

    public int getCabin() {
        return cabin;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
