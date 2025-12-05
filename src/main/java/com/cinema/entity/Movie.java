package com.cinema.entity;

public class Movie extends Content {

    private Integer durationMin;

    public Movie() {
        super();
    }


    public Movie(Long id, String title, String originalTitle, String description,
                 Integer releaseYear, Double rating, Integer durationMin) {

        super(id, title, originalTitle, description, releaseYear, rating, null);
        this.durationMin = durationMin;
    }

    public Integer getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
    }

    @Override
    public String toString() {
        return "Movie {" +
                "id=" + getId() +
                ", title='" + getTitle() + '\'' +
                ", originalTitle='" + getOriginalTitle() + '\'' +
                ", description='" + getDescription() + '\'' +
                ", rating=" + getRating() +
                ", duration=" + durationMin + " min" +
                '}';
    }
}