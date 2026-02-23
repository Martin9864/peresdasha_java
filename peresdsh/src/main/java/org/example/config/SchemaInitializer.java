package org.example.config;

import java.sql.Connection;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SchemaInitializer {
    private static final Logger log = Logger.getLogger(SchemaInitializer.class.getName());
    private final DbManager db;

    public SchemaInitializer(DbManager db) {
        this.db = db;
    }

    public void init() {
        String createParts = """
                CREATE TABLE IF NOT EXISTS parts(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    price NUMERIC NOT NULL,
                    quantity INTEGER NOT NULL CHECK(quantity >= 0)
                );
                """;

        String createOrders = """
                CREATE TABLE IF NOT EXISTS orders(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    customer_name TEXT NOT NULL,
                    part_id INTEGER NOT NULL,
                    quantity INTEGER NOT NULL CHECK(quantity > 0),
                    status TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    FOREIGN KEY(part_id) REFERENCES parts(id)
                );
                """;

        try (Connection c = db.getConnection();
             Statement st = c.createStatement()) {

            st.execute(createParts);
            st.execute(createOrders);

        } catch (Exception e) {
            log.log(Level.SEVERE, "Failed to init schema", e);
            throw new RuntimeException(e);
        }
    }
}
