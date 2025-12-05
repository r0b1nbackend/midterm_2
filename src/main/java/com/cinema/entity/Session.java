package com.cinema.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Session {

    private Long id;
    private Movie movie;             // Фильм, который показывают
    private LocalDateTime startTime; // Дата и время начала
    private BigDecimal price;        // Цена билета
    private String hallName;         // Название зала (например, "Зал 1")

    // Форматтер для красивого вывода даты в консоль (день-месяц-год часы:минуты)
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // 1. Пустой конструктор
    public Session() {
    }

    // 2. Конструктор без ID (для создания нового сеанса)
    public Session(Movie movie, LocalDateTime startTime, BigDecimal price, String hallName) {
        this.movie = movie;
        this.startTime = startTime;
        this.price = price;
        this.hallName = hallName;
    }

    // 3. Полный конструктор (из БД)
    public Session(Long id, Movie movie, LocalDateTime startTime, BigDecimal price, String hallName) {
        this.id = id;
        this.movie = movie;
        this.startTime = startTime;
        this.price = price;
        this.hallName = hallName;
    }

    // --- Полезный метод ---
    // Вычисляет время окончания сеанса (Начало + длительность фильма)
    public LocalDateTime getEndTime() {
        if (movie != null && startTime != null && movie.getDurationMin() != null) {
            return startTime.plusMinutes(movie.getDurationMin());
        }
        return startTime; // Если данных нет, возвращаем начало (как заглушку)
    }

    // --- Геттеры и Сеттеры ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getHallName() {
        return hallName;
    }

    public void setHallName(String hallName) {
        this.hallName = hallName;
    }

    @Override
    public String toString() {
        // Пример вывода: "18:30 | Начало (2010) | 350.00 RUB"
        return String.format("%s | %-20s | %s | Hall: %s",
                startTime.format(FORMATTER),
                (movie != null ? movie.getTitle() : "Unknown Movie"),
                price,
                hallName);
    }
}