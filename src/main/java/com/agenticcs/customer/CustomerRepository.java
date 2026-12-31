package com.agenticcs.customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.h2.jdbcx.JdbcDataSource;
import org.springframework.stereotype.Repository;

/** Customers in an embedded H2 database, read and written with plain JDBC. */
@Repository
public class CustomerRepository {

    private final JdbcDataSource dataSource = new JdbcDataSource();

    public CustomerRepository() {
        this("jdbc:h2:mem:customers-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    CustomerRepository(String url) {
        dataSource.setURL(url);
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS customer ("
                    + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(200) NOT NULL, "
                    + "email VARCHAR(200) NOT NULL, "
                    + "created_at TIMESTAMP WITH TIME ZONE NOT NULL)");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create schema", e);
        }
    }

    public Customer create(String name, String email, OffsetDateTime createdAt) {
        String sql = "INSERT INTO customer (name, email, created_at) VALUES (?, ?, ?)";
        try (Connection c = dataSource.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setObject(3, createdAt);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return findById(keys.getLong(1)).orElseThrow();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create customer", e);
        }
    }

    public Optional<Customer> findById(long id) {
        try (Connection c = dataSource.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id, name, email, created_at FROM customer WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                OffsetDateTime created = rs.getObject("created_at", OffsetDateTime.class);
                return Optional.of(new Customer(rs.getLong("id"), rs.getString("name"),
                        rs.getString("email"), created));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read customer " + id, e);
        }
    }

}
