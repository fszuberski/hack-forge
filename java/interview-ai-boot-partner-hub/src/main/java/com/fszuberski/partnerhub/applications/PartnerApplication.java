package com.fszuberski.partnerhub.applications;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "partner_application")
public class PartnerApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String partner;
    private String reference;
    private String legalName;
    private String state;
    private int revision;

    protected PartnerApplication() {}

    public long id() {
        return id;
    }

    public int revision() {
        return revision;
    }

    public ApplicationView view() {
        return new ApplicationView(partner, reference, legalName, state, revision);
    }

    public void submit() {
        state = "IN_REVIEW";
        revision++;
    }
}
