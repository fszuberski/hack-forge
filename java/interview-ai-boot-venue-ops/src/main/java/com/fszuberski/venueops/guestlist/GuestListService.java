package com.fszuberski.venueops.guestlist;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class GuestListService {
    private final JdbcClient db;

    GuestListService(JdbcClient db) {
        this.db = db;
    }

    GuestPass pass(String reference) {
        return db.sql("SELECT * FROM guest_pass WHERE reference = ?")
                .param(reference).query(GuestPass.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public GuestPass move(String reference, String zone) {
        if (!Set.of("east", "west").contains(zone)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        db.sql("UPDATE guest_pass SET zone = ? WHERE reference = ?").params(zone, reference).update();
        return pass(reference);
    }
}
