package com.fszuberski.venueops.concessions;

import com.fszuberski.venueops.reservations.ReservationRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class ConcessionService {
    private final JdbcClient db;
    private final ReservationRepository reservations;

    ConcessionService(JdbcClient db, ReservationRepository reservations) {
        this.db = db;
        this.reservations = reservations;
    }

    List<MenuItem> menu() {
        return db.sql("SELECT * FROM menu_item ORDER BY label").query(MenuItem.class).list();
    }

    @Transactional
    public OrderReceipt order(String reference, SnackRequest request) {
        if (request.quantity() < 1 || request.quantity() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (!reservations.require(reference).confirmed()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        var item = db.sql("SELECT * FROM menu_item WHERE sku = ?").param(request.sku())
                .query(MenuItem.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        int cost = item.unitPrice() * request.quantity();
        db.sql("INSERT INTO snack_order(reference, sku, quantity, total_cents) VALUES (?, ?, ?, ?)")
                .params(reference, item.sku(), request.quantity(), cost).update();
        return new OrderReceipt(item.sku(), request.quantity(), cost);
    }
}
