package com.cinema.dao;

import com.cinema.config.Database;
import com.cinema.entity.Session;
import com.cinema.entity.Ticket;
import com.cinema.entity.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TicketDAO implements CRUDRepository<Ticket> {

    private final SessionDAO sessionDAO = new SessionDAO();
    private final UserDAO userDAO = new UserDAO();

    private static final String INSERT_SQL = "INSERT INTO tickets (user_id, session_id, row_number, seat_number, status, purchase_time) VALUES (?, ?, ?, ?, ?::ticket_status, ?)";
    private static final String SELECT_BY_USER = "SELECT * FROM tickets WHERE user_id = ? ORDER BY purchase_time DESC";
    private static final String CHECK_SEAT = "SELECT COUNT(*) FROM tickets WHERE session_id = ? AND row_number = ? AND seat_number = ? AND status = 'PAID'";

    // Стандартные методы (упрощены для краткости, так как фокус на бронировании)
    @Override
    public boolean save(Ticket ticket) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, ticket.getUser().getId());
            stmt.setLong(2, ticket.getSession().getId());
            stmt.setInt(3, ticket.getRowNumber());
            stmt.setInt(4, ticket.getSeatNumber());
            stmt.setString(5, ticket.getStatus().name());
            stmt.setTimestamp(6, Timestamp.valueOf(ticket.getPurchaseTime()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) ticket.setId(generatedKeys.getLong(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка продажи билета (возможно место занято): " + e.getMessage());
        }
        return false;
    }

    // Проверка: Занято ли место?
    public boolean isSeatOccupied(Long sessionId, int row, int seat) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(CHECK_SEAT)) {

            stmt.setLong(1, sessionId);
            stmt.setInt(2, row);
            stmt.setInt(3, seat);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // Если count > 0, значит место занято
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // История билетов пользователя
    public List<Ticket> findAllByUserId(Long userId) {
        List<Ticket> tickets = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USER)) {

            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tickets;
    }

    // Остальные методы CRUD можно оставить пустыми или реализовать по аналогии, если понадобятся
    @Override public Optional<Ticket> findById(Long id) { return Optional.empty(); }
    @Override public List<Ticket> findAll() { return new ArrayList<>(); }
    @Override public boolean update(Ticket entity) { return false; }
    @Override public boolean delete(Long id) { return false; }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        // Подгружаем связанные сущности (ленивая загрузка)
        User user = userDAO.findById(rs.getLong("user_id")).orElse(null);
        Session session = sessionDAO.findById(rs.getLong("session_id")).orElse(null);

        return new Ticket(
                rs.getLong("id"),
                user,
                session,
                rs.getInt("row_number"),
                rs.getInt("seat_number"),
                Ticket.TicketStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("purchase_time").toLocalDateTime()
        );
    }
}