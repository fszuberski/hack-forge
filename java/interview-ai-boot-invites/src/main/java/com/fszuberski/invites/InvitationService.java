package com.fszuberski.invites;

import java.time.Clock;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class InvitationService {
    private final JdbcClient db;
    private final Clock clock;

    InvitationService(JdbcClient db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    record Receipt(String id, String applicant, long redeemedAt) {}

    Optional<Receipt> redeem(String id, String applicant) {
        int changed = db.sql("UPDATE invitations SET redeemed_by = ? WHERE id = ?")
                .params(applicant, id).update();
        if (changed == 0) return Optional.empty();
        return Optional.of(new Receipt(id, applicant, clock.instant().getEpochSecond()));
    }
}
