package com.cinema.entity;

public class Series extends Content {

    private Integer endYear;      // Год окончания (null, если сериал еще идет)
    private Integer seasonCount;  // Количество сезонов
    private Integer episodeCount; // Общее количество эпизодов

    // 1. Пустой конструктор
    public Series() {
        super();
    }

    // 2. Полный конструктор
    public Series(Long id, String title, String originalTitle, String description,
                  Integer releaseYear, Double rating, String posterUrl,
                  Integer endYear, Integer seasonCount, Integer episodeCount) {

        // Отдаем общие поля родителю (Content)
        super(id, title, originalTitle, description, releaseYear, rating, posterUrl);

        this.endYear = endYear;
        this.seasonCount = seasonCount;
        this.episodeCount = episodeCount;
    }

    // --- Геттеры и Сеттеры ---

    public Integer getEndYear() {
        return endYear;
    }

    public void setEndYear(Integer endYear) {
        this.endYear = endYear;
    }

    public Integer getSeasonCount() {
        return seasonCount;
    }

    public void setSeasonCount(Integer seasonCount) {
        this.seasonCount = seasonCount;
    }

    public Integer getEpisodeCount() {
        return episodeCount;
    }

    public void setEpisodeCount(Integer episodeCount) {
        this.episodeCount = episodeCount;
    }

    @Override
    public String toString() {
        String status = (endYear == null) ? "Ongoing" : String.valueOf(endYear);

        return "Series {" +
                "id=" + id +
                ", " + super.toString() +
                ", Years: " + releaseYear + " - " + status +
                ", Seasons: " + seasonCount +
                '}';
    }
}