package com.cinema.dao;

import com.cinema.config.Database;
import com.cinema.entity.Movie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MovieDAO implements CRUDRepository<Movie> {

    // SQL-запросы вынесены в константы для удобства чтения
    private static final String INSERT_SQL = "INSERT INTO movies (title, original_title, description, release_year, rating, poster_url, duration_min) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM movies WHERE id = ?";
    private static final String SELECT_ALL = "SELECT * FROM movies ORDER BY id";
    private static final String UPDATE_SQL = "UPDATE movies SET title=?, original_title=?, description=?, release_year=?, rating=?, poster_url=?, duration_min=? WHERE id=?";
    private static final String DELETE_SQL = "DELETE FROM movies WHERE id = ?";

    // Дополнительный запрос для поиска
    private static final String SEARCH_BY_TITLE = "SELECT * FROM movies WHERE LOWER(title) LIKE LOWER(?) OR LOWER(original_title) LIKE LOWER(?)";

    @Override
    public boolean save(Movie movie) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setMovieParams(stmt, movie);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                // Получаем сгенерированный БД ID и устанавливаем его в объект
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        movie.setId(generatedKeys.getLong(1));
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
    public Optional<Movie> findById(Long id) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToMovie(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Movie> findAll() {
        List<Movie> movies = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL)) {

            while (rs.next()) {
                movies.add(mapResultSetToMovie(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    @Override
    public boolean update(Movie movie) {
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            setMovieParams(stmt, movie);
            stmt.setLong(8, movie.getId()); // ID идет последним параметром в WHERE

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

    // --- Дополнительный метод (Специфичный для MovieDAO, не из интерфейса) ---

    public List<Movie> searchByTitle(String query) {
        List<Movie> movies = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SEARCH_BY_TITLE)) {

            String pattern = "%" + query + "%"; // Ищем вхождение строки
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    movies.add(mapResultSetToMovie(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }

    // --- Вспомогательные методы (Private) ---

    // Заполнение параметров запроса (чтобы не дублировать код в save и update)
    private void setMovieParams(PreparedStatement stmt, Movie movie) throws SQLException {
        stmt.setString(1, movie.getTitle());
        stmt.setString(2, movie.getOriginalTitle());
        stmt.setString(3, movie.getDescription());
        stmt.setInt(4, movie.getReleaseYear());
        stmt.setDouble(5, movie.getRating());
        stmt.setString(6, movie.getPosterUrl());
        stmt.setInt(7, movie.getDurationMin());
    }

    // Преобразование строки таблицы в объект Java
    private Movie mapResultSetToMovie(ResultSet rs) throws SQLException {
        // 1. Считываем данные, которые ЕСТЬ в базе
        Long id = rs.getLong("id");
        String title = rs.getString("title");
        String originalTitle = rs.getString("original_title");
        String description = rs.getString("description");
        Integer releaseYear = rs.getInt("release_year");
        Integer durationMin = rs.getInt("duration_min");
        Double rating = rs.getDouble("rating");
        return new Movie(
                id,
                title,
                originalTitle,
                description,
                releaseYear,
                rating,
                durationMin
        );
    }
}