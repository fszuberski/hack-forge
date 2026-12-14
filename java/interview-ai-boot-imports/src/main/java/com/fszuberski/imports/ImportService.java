package com.fszuberski.imports;

import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

@Service
class ImportService {
    private final JdbcClient db;

    ImportService(JdbcClient db) {
        this.db = db;
    }

    record Result(int index, String status) {}

    List<Result> upload(String partner, List<Customer> rows) {
        var results = new ArrayList<Result>();
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            int inserted = db.sql("""
                    INSERT INTO customers(partner, reference, country) VALUES (?, ?, ?)
                    ON CONFLICT (partner, reference) DO NOTHING
                    """).params(partner, row.reference(), row.country()).update();
            results.add(new Result(i, inserted == 1 ? "CREATED" : "DUPLICATE"));
        }
        return results;
    }
}
