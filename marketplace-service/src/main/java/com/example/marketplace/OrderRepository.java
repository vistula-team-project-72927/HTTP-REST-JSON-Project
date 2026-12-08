package com.example.marketplace;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private static final String DB_URL = "jdbc:sqlite:marketplace.db";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    @PostConstruct
    public void initDb() {
        String sql = """
                CREATE TABLE IF NOT EXISTS orders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    customer_name TEXT NOT NULL,
                    product_id INTEGER NOT NULL,
                    quantity INTEGER NOT NULL CHECK(quantity > 0),
                    unit_price REAL NOT NULL,
                    total REAL NOT NULL,
                    status TEXT NOT NULL DEFAULT 'CONFIRMED'
                )
                """;
        try (Connection con = connect();
             Statement stmt = con.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize marketplace database", e);
        }
    }

    public Order create(String customerName, int productId, int quantity, double unitPrice, double total) {
        String sql = """
                INSERT INTO orders(customer_name, product_id, quantity, unit_price, total)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customerName);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.setDouble(4, unitPrice);
            ps.setDouble(5, total);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return findById(id).orElseThrow();
                }
            }
            throw new SQLException("Failed to retrieve generated order ID");
        } catch (SQLException e) {
            throw new RuntimeException("Database error inserting order", e);
        }
    }

    public Optional<Order> findById(int id) {
        String sql = "SELECT id, customer_name, product_id, quantity, unit_price, total, status FROM orders WHERE id = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database error querying order " + id, e);
        }
    }

    public List<Order> findAll() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, customer_name, product_id, quantity, unit_price, total, status FROM orders ORDER BY id";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapRow(rs));
            }
            return orders;
        } catch (SQLException e) {
            throw new RuntimeException("Database error querying orders", e);
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getString("customer_name"),
                rs.getInt("product_id"),
                rs.getInt("quantity"),
                rs.getDouble("unit_price"),
                rs.getDouble("total"),
                rs.getString("status")
        );
    }
}
