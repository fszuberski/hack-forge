package com.fszuberski.partnerhub.partners;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class PartnerService {
    private final JdbcClient db;

    PartnerService(JdbcClient db) {
        this.db = db;
    }

    PartnerProfile profile(String partner) {
        return db.sql("SELECT * FROM partner WHERE code = ?").param(partner)
                .query(PartnerProfile.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    List<Contact> contacts(String partner) {
        profile(partner);
        return db.sql("SELECT channel, destination FROM partner_contact WHERE partner = ? ORDER BY channel")
                .param(partner).query(Contact.class).list();
    }

    void replace(String partner, Contact contact) {
        profile(partner);
        db.sql("""
                INSERT INTO partner_contact(partner, channel, destination) VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE destination = ?
                """).params(partner, contact.channel(), contact.destination(), contact.destination()).update();
    }
}
