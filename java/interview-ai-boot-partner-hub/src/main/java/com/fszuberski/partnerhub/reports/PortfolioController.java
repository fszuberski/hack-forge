package com.fszuberski.partnerhub.reports;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PortfolioController {
    private final JdbcClient db;

    PortfolioController(JdbcClient db) {
        this.db = db;
    }

    @GetMapping("/ops/reports/{partner}/portfolio")
    PortfolioReport portfolio(@PathVariable String partner) {
        var counts = db.sql("""
                SELECT state, count(*) AS total FROM partner_application
                WHERE partner = ? GROUP BY state ORDER BY state
                """).param(partner).query(StageCount.class).list();
        return PortfolioReport.from(counts);
    }
}
