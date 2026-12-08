package com.example.supplier;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    private static final String DB_URL = "jdbc:sqlite:supplier.db";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    @PostConstruct
    public void initDb() {
        String createTableSql = """
                CREATE TABLE IF NOT EXISTS products (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    description TEXT NOT NULL DEFAULT '',
                    price REAL NOT NULL CHECK(price >= 0),
                    stock INTEGER NOT NULL CHECK(stock >= 0)
                )
                """;
        try (Connection con = connect();
             Statement stmt = con.createStatement()) {
            stmt.execute(createTableSql);

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    seedProducts(con);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize supplier database", e);
        }
    }

    private void seedProducts(Connection con) throws SQLException {
        String insertSql = "INSERT INTO products(name, description, price, stock) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(insertSql)) {
            addBatch(ps, "Wireless Mouse", "Ergonomic wireless mouse", 59.99, 25);
            addBatch(ps, "Mechanical Keyboard", "Compact mechanical keyboard", 249.00, 12);
            addBatch(ps, "USB-C Hub", "Seven-port USB-C hub", 129.50, 18);
            ps.executeBatch();
        }
    }

    private void addBatch(PreparedStatement ps, String name, String desc, double price, int stock) throws SQLException {
        ps.setString(1, name);
        ps.setString(2, desc);
        ps.setDouble(3, price);
        ps.setInt(4, stock);
        ps.addBatch();
    }

    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, description, price, stock FROM products ORDER BY id";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(mapRow(rs));
            }
            return products;
        } catch (SQLException e) {
            throw new RuntimeException("Database error querying products", e);
        }
    }

    public Optional<Product> findById(int id) {
        String sql = "SELECT id, name, description, price, stock FROM products WHERE id = ?";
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
            throw new RuntimeException("Database error querying product " + id, e);
        }
    }

    public Product create(String name, String description, double price, int stock) {
        String sql = "INSERT INTO products(name, description, price, stock) VALUES (?, ?, ?, ?)";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return findById(id).orElseThrow();
                }
            }
            throw new SQLException("Failed to retrieve generated product ID");
        } catch (SQLException e) {
            throw new RuntimeException("Database error inserting product", e);
        }
    }

    public Optional<Product> update(int id, String name, String description, double price, int stock) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock = ? WHERE id = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setDouble(3, price);
            ps.setInt(4, stock);
            ps.setInt(5, id);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                return Optional.empty();
            }
            return findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Database error updating product " + id, e);
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Database error deleting product " + id, e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getInt("stock")
        );
    }
}
