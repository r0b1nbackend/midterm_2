package com.cinema.dao;

import com.cinema.config.Database;
import com.cinema.entity.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO implements CRUDRepository<User> {

    // SQL Запросы
    private static final String INSERT_SQL = "INSERT INTO users (username, password, role, created_at) VALUES (?, ?, ?::user_role, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM users WHERE id = ?";
    private static final String SELECT_BY_USERNAME = "SELECT * FROM users WHERE username = ?";
    private static final String SELECT_ALL = "SELECT * FROM users ORDER BY id";
    private static final String UPDATE_SQL = "UPDATE users SET username=?, password=?, role=?::user_role WHERE id=?";
    private static final String DELETE_SQL = "DELETE FROM users WHERE id = ?";

    @Override
    public boolean save(User user) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name()); // Enum в строку ("ADMIN" или "USER")
            stmt.setTimestamp(4, Timestamp.valueOf(user.getCreatedAt()));

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setId(generatedKeys.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            // Ошибка часто возникает, если такой username уже занят (UNIQUE constraint)
            System.err.println("Error saving user: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    // --- Специфичный метод для UserDAO (для авторизации) ---
    public Optional<User> findByUsername(String username) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USERNAME)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public boolean update(User user) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setLong(4, user.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean delete(Long id) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Вспомогательный метод маппинга
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        // Конвертируем строку из БД в Java Enum
        User.Role role = User.Role.valueOf(rs.getString("role"));

        return new User(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password"),
                role,
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}