package com.cinema.entity;

public abstract class Content {

    protected Long id;
    protected String title;           // Название (на русском/локальном)
    protected String originalTitle;   // Оригинальное название (для парсинга/поиска)
    protected String description;     // Описание сюжета
    protected Integer releaseYear;    // Год выхода
    protected Double rating;          // Рейтинг (например, с IMDB/Kinopoisk)
    protected String posterUrl;       // Ссылка на постер

    // 1. Пустой конструктор
    public Content() {
    }

    // 2. Полный конструктор (будет использоваться в дочерних классах через super)
    public Content(Long id, String title, String originalTitle, String description, Integer releaseYear, Double rating, String posterUrl) {
        this.id = id;
        this.title = title;
        this.originalTitle = originalTitle;
        this.description = description;
        this.releaseYear = releaseYear;
        this.rating = rating;
        this.posterUrl = posterUrl;
    }

    // --- Геттеры и Сеттеры ---
    // (Их можно генерировать автоматически в IDE: Alt+Insert -> Getter and Setter)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    @Override
    public String toString() {
        return "Title: " + title + " (" + releaseYear + ")\n" +
                "Original: " + originalTitle + "\n" +
                "Rating: " + rating + "\n" +
                "Desc: " + description;
    }
}