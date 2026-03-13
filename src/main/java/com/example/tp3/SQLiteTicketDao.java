package com.example.tp3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLiteTicketDao implements TicketDao {

    private SupportTicket mapRow(ResultSet rs) throws SQLException {
        return new SupportTicket(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("customer_name"),
            rs.getString("priority"),
            LocalDate.parse(rs.getString("created_at")),
            rs.getString("description"),
            rs.getInt("urgent") == 1,
            rs.getString("status")
        );
    }

    @Override
    public SupportTicket insert(SupportTicket ticket) {
        String sql = """
            INSERT INTO support_tickets
            (title, customer_name, priority, created_at, description, urgent, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getCustomerName());
            ps.setString(3, ticket.getPriority());
            ps.setString(4, ticket.getCreatedAt().toString());
            ps.setString(5, ticket.getDescription());
            ps.setInt(6, ticket.isUrgent() ? 1 : 0);
            ps.setString(7, ticket.getStatus());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return ticket.withId(keys.getLong(1));
                }
            }

            throw new IllegalStateException("Insertion effectuee sans id genere");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL insert", e);
        }
    }

    @Override
    public List<SupportTicket> findAll() {
        String sql = "SELECT * FROM support_tickets ORDER BY id DESC";
        List<SupportTicket> result = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL findAll", e);
        }
    }

    @Override
    public Optional<SupportTicket> findById(long id) {
        String sql = "SELECT * FROM support_tickets WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL findById", e);
        }
    }

    @Override
    public List<SupportTicket> searchByTitleOrCustomer(String keyword) {
        String sql = """
            SELECT * FROM support_tickets
            WHERE LOWER(title) LIKE ? OR LOWER(customer_name) LIKE ?
            ORDER BY id DESC
            """;

        String like = "%" + keyword.toLowerCase().trim() + "%";
        List<SupportTicket> result = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL search", e);
        }
    }

    @Override
    public void update(SupportTicket ticket) {
        if (ticket.getId() <= 0) {
            throw new IllegalArgumentException("Impossible de mettre a jour un ticket sans id");
        }

        String sql = """
            UPDATE support_tickets
            SET title = ?, customer_name = ?, priority = ?, created_at = ?,
                description = ?, urgent = ?, status = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getCustomerName());
            ps.setString(3, ticket.getPriority());
            ps.setString(4, ticket.getCreatedAt().toString());
            ps.setString(5, ticket.getDescription());
            ps.setInt(6, ticket.isUrgent() ? 1 : 0);
            ps.setString(7, ticket.getStatus());
            ps.setLong(8, ticket.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL update", e);
        }
    }

    @Override
    public void deleteById(long id) {
        String sql = "DELETE FROM support_tickets WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL deleteById", e);
        }
    }

    @Override
    public void deleteAll() {
        String sql = "DELETE FROM support_tickets";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur SQL deleteAll", e);
        }
    }
}