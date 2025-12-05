package com.cinema.dao;

import com.cinema.config.Database;
import com.cinema.entity.Movie;
import com.cinema.entity.Session;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SessionDAO implements CRUDRepository<Session> {

    private final MovieDAO movieDAO = new MovieDAO(); // Нужно, чтобы доставать фильмы по ID

    // SQL запросы
    private static final String INSERT_SQL = "INSERT INTO sessions (movie_id, start_time, price, hall_name) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM sessions WHERE id = ?";
    private static final String SELECT_ALL = "SELECT * FROM sessions ORDER BY start_time";
    private static final String UPDATE_SQL = "UPDATE sessions SET movie_id=?, start_time=?, price=?, hall_name=? WHERE id=?";
    private static final String DELETE_SQL = "DELETE FROM sessions WHERE id = ?";

    // запрос: найти все сеансы на конкретный фильм (понадобится для расписания)
    private static final String SELECT_BY_MOVIE = "SELECT * FROM sessions WHERE movie_id = ? ORDER BY start_time";

    @Override
    public boolean save(Session session) {
        // Проверка: нельзя создать сеанс без фильма
        if (session.getMovie() == null || session.getMovie().getId() == null) {
            System.out.println("Error: Session must have a valid Movie with ID.");
            return false;
        }

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setSessionParams(stmt, session);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        session.setId(generatedKeys.getLong(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Optional<Session> findById(Long id) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToSession(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Session> findAll() {
        List<Session> sessions = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL)) {

            while (rs.next()) {
                sessions.add(mapResultSetToSession(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sessions;
    }

    @Override
    public boolean update(Session session) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            setSessionParams(stmt, session);
            stmt.setLong(5, session.getId());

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

//метод: найти сеансы конкретного фильма
    public List<Session> findByMovieId(Long movieId) {
        List<Session> sessions = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_MOVIE)) {

            stmt.setLong(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapResultSetToSession(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sessions;
    }


    private void setSessionParams(PreparedStatement stmt, Session session) throws SQLException {
        // Мы берем ID фильма из объекта Movie
        stmt.setLong(1, session.getMovie().getId());

        // Конвертируем Java LocalDateTime в SQL Timestamp
        stmt.setTimestamp(2, Timestamp.valueOf(session.getStartTime()));

        // BigDecimal передается как есть
        stmt.setBigDecimal(3, session.getPrice());

        stmt.setString(4, session.getHallName());
    }

    private Session mapResultSetToSession(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        long movieId = rs.getLong("movie_id");
        Timestamp startTime = rs.getTimestamp("start_time");

        // Мы получили movieId (число), но нам нужен объект Movie.
        // Мы просим movieDAO найти этот фильм.
        // .orElse(null) значит: если фильм удален (чего быть не должно из-за constraint), вернем null.
        Movie movie = movieDAO.findById(movieId).orElse(null);

        return new Session(
                id,
                movie,
                startTime.toLocalDateTime(), // Конвертация обратно в Java Date
                rs.getBigDecimal("price"),
                rs.getString("hall_name")
        );
    }
}