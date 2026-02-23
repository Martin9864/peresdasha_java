package org.example.service;

import org.example.config.DbManager;
import org.example.model.OrderStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class InventoryService {
    private static final Logger log = Logger.getLogger(InventoryService.class.getName());
    private final DbManager db;

    public InventoryService(DbManager db) {
        this.db = db;
    }

    public long placeOrder(String customerName, long partId, int qty) {
        String selectPart = "SELECT quantity FROM parts WHERE id = ?";
        String updatePart = "UPDATE parts SET quantity = quantity - ? WHERE id = ?";
        String insertOrder = "INSERT INTO orders(customer_name, part_id, quantity, status, created_at) VALUES(?,?,?,?,datetime('now'))";

        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);


            int currentQty;
            try (PreparedStatement ps = c.prepareStatement(selectPart)) {
                ps.setLong(1, partId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        c.rollback();
                        return -1;
                    }
                    currentQty = rs.getInt("quantity");
                }
            }

            if (currentQty < qty) {
                c.rollback();
                return -2;
            }


            try (PreparedStatement ps = c.prepareStatement(updatePart)) {
                ps.setInt(1, qty);
                ps.setLong(2, partId);
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    c.rollback();
                    return -3;
                }
            }


            long orderId;
            try (PreparedStatement ps = c.prepareStatement(insertOrder, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, customerName);
                ps.setLong(2, partId);
                ps.setInt(3, qty);
                ps.setString(4, OrderStatus.NEW.name());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    orderId = keys.next() ? keys.getLong(1) : -4;
                }
            }

            c.commit();
            return orderId;

        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in placeOrder transaction", e);
            return -99;
        }
    }
}