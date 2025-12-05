package com.cinema.service;

import com.cinema.dao.MovieDAO;
import com.cinema.dao.SessionDAO;
import com.cinema.entity.Movie;
import com.cinema.entity.Session;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class AdminService {

    private final MovieDAO movieDAO = new MovieDAO();
    private final SessionDAO sessionDAO = new SessionDAO();

    // Форматтер для ввода даты (например: "05-12-2023 18:30")
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // --- Управление Фильмами ---

    /**
     * Создание нового фильма вручную
     */
    public boolean createMovie(String title, String originalTitle, String desc, int year, int durationMin) {
        // Простая валидация
        if (title == null || title.isEmpty() || durationMin <= 0) {
            System.out.println("Ошибка: Некорректные данные фильма.");
            return false;
        }

        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setOriginalTitle(originalTitle);
        movie.setDescription(desc);
        movie.setReleaseYear(year);
        movie.setDurationMin(durationMin);
        movie.setRating(0.0); // Рейтинг пока 0, потом можно обновить

        boolean result = movieDAO.save(movie);
        if (result) {
            System.out.println("Фильм '" + title + "' успешно создан.");
        }
        return result;
    }

    /**
     * Удаление фильма (и всех его сеансов каскадно)
     */
    public boolean deleteMovie(Long movieId) {
        Optional<Movie> movie = movieDAO.findById(movieId);
        if (movie.isPresent()) {
            // В базе стоит ON DELETE CASCADE, так что сеансы удалятся сами
            boolean result = movieDAO.delete(movieId);
            if (result) {
                System.out.println("Фильм удален.");
            }
            return result;
        } else {
            System.out.println("Фильм с ID " + movieId + " не найден.");
            return false;
        }
    }

    // --- Управление Сеансами ---

    /**
     * Создание сеанса
     * @param movieId ID фильма
     * @param dateTimeStr Строка времени "dd-MM-yyyy HH:mm"
     * @param price Цена
     */
    public boolean createSession(Long movieId, String dateTimeStr, BigDecimal price, String hallName) {
        // 1. Проверяем, существует ли фильм
        Optional<Movie> movieOpt = movieDAO.findById(movieId);
        if (movieOpt.isEmpty()) {
            System.out.println("Ошибка: Фильм с ID " + movieId + " не существует.");
            return false;
        }

        // 2. Парсим дату
        LocalDateTime startTime;
        try {
            startTime = LocalDateTime.parse(dateTimeStr, FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка формата даты. Используйте: дд-мм-гггг чч:мм");
            return false;
        }

        // 3. Проверка логики: нельзя создать сеанс в прошлом
        if (startTime.isBefore(LocalDateTime.now())) {
            System.out.println("Ошибка: Нельзя создать сеанс в прошлом.");
            return false;
        }

        // 4. Создаем и сохраняем
        Session session = new Session(movieOpt.get(), startTime, price, hallName);
        boolean result = sessionDAO.save(session);

        if (result) {
            System.out.println("Сеанс успешно добавлен на " + dateTimeStr);
        }
        return result;
    }

    /**
     * Удаление сеанса
     */
    public boolean deleteSession(Long sessionId) {
        if (sessionDAO.delete(sessionId)) {
            System.out.println("Сеанс отменен.");
            return true;
        } else {
            System.out.println("Не удалось найти или удалить сеанс.");
            return false;
        }
    }
}