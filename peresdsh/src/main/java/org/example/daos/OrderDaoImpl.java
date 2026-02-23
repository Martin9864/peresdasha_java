package org.example.daos;

import org.example.config.DbManager;
import org.example.daos.OrderDao;
import org.example.model.Order;
import org.example.model.OrderStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderDaoImpl implements OrderDao {
    private static final Logger log = Logger.getLogger(OrderDaoImpl.class.getName());
    private final DbManager db;

    public OrderDaoImpl(DbManager db) {
        this.db = db;
    }

    @Override
    public long create(Order order) {
        String sql = "INSERT INTO orders(customer_name, part_id, quantity, status, created_at) VALUES(?,?,?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, order.getCustomerName());
            ps.setLong(2, order.getPartId());
            ps.setInt(3, order.getQuantity());
            ps.setString(4, order.getStatus().name());
            ps.setString(5, LocalDateTime.now().toString());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return -1;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in create order", e);
            return -1;
        }
    }

    @Override
    public Optional<Order> findById(long id) {
        String sql = "SELECT id, customer_name, part_id, quantity, status, created_at FROM orders WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in findById order", e);
            return Optional.empty();
        }
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT id, customer_name, part_id, quantity, status, created_at FROM orders ORDER BY id";
        List<Order> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in findAll orders", e);
        }
        return list;
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        String sql = "SELECT id, customer_name, part_id, quantity, status, created_at FROM orders WHERE status=? ORDER BY id";
        List<Order> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in findByStatus orders", e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(long id, OrderStatus status) {
        String sql = "UPDATE orders SET status=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in updateStatus order", e);
            return false;
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM orders WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in delete order", e);
            return false;
        }
    }

    private Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setPartId(rs.getLong("part_id"));
        o.setQuantity(rs.getInt("quantity"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        o.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        return o;
    }
}