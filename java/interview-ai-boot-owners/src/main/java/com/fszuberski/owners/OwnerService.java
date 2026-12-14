package com.fszuberski.owners;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class OwnerService {
    private final JdbcClient db;

    OwnerService(JdbcClient db) {
        this.db = db;
    }

    List<Owner> list(String company) {
        return db.sql("SELECT person, basis_points FROM owners WHERE company = ? ORDER BY person")
                .param(company).query(Owner.class).list();
    }

    void replace(String company, List<Owner> owners) {
        db.sql("DELETE FROM owners WHERE company = ?").param(company).update();
        for (var owner : owners) {
            db.sql("INSERT INTO owners VALUES (?, ?, ?)")
                    .params(company, owner.person(), owner.basisPoints()).update();
        }
    }
}
