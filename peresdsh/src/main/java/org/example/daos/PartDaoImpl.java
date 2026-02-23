package org.example.daos;

import org.example.config.DbManager;
import org.example.daos.PartDao;
import org.example.model.Part;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PartDaoImpl implements PartDao {
    private static final Logger log = Logger.getLogger(PartDaoImpl.class.getName());
    private final DbManager db;

    public PartDaoImpl(DbManager db) {
        this.db = db;
    }

    @Override
    public long create(Part part) {
        String sql = "INSERT INTO parts(name, price, quantity) VALUES(?,?,?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, part.getName());
            ps.setBigDecimal(2, part.getPrice());
            ps.setInt(3, part.getQuantity());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return -1;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in create part", e);
            return -1;
        }
    }

    @Override
    public Optional<Part> findById(long id) {
        String sql = "SELECT id, name, price, quantity FROM parts WHERE id = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in findById part", e);
            return Optional.empty();
        }
    }

    @Override
    public List<Part> findAll() {
        String sql = "SELECT id, name, price, quantity FROM parts ORDER BY id";
        List<Part> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in findAll parts", e);
        }
        return list;
    }

    @Override
    public List<Part> findByNameLike(String pattern) {
        String sql = "SELECT id, name, price, quantity FROM parts WHERE name LIKE ? ORDER BY id";
        List<Part> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in findByNameLike parts", e);
        }
        return list;
    }

    @Override
    public boolean update(Part part) {
        String sql = "UPDATE parts SET name=?, price=?, quantity=? WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, part.getName());
            ps.setBigDecimal(2, part.getPrice());
            ps.setInt(3, part.getQuantity());
            ps.setLong(4, part.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in update part", e);
            return false;
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM parts WHERE id=?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "DB error in delete part", e);
            return false;
        }
    }

    private Part map(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String name = rs.getString("name");
        BigDecimal price = rs.getBigDecimal("price");
        int quantity = rs.getInt("quantity");
        return new Part(id, name, price, quantity);
    }
}