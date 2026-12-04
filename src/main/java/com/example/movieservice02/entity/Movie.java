package com.example.movieservice02.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "movie")
public class Movie {

    @Id
    private Long id;

    private String title;
    private Double voteAverage;
    private Integer voteCount;
    private LocalDate releaseDate;
    private Long revenue;
    private Integer runtime;
    private String backdropPath;
    private Long budget;
    private String homepage;
    private String overview;
    private Double popularity;
    private String posterPath;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> genres;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> themes;

    protected Movie() {
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Double getVoteAverage() {
        return voteAverage;
    }

    public Integer getVoteCount() {
        return voteCount;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public Long getRevenue() {
        return revenue;
    }

    public Integer getRuntime() {
        return runtime;
    }

    public String getBackdropPath() {
        return backdropPath;
    }

    public Long getBudget() {
        return budget;
    }

    public String getHomepage() {
        return homepage;
    }

    public String getOverview() {
        return overview;
    }

    public Double getPopularity() {
        return popularity;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public List<String> getGenres() {
        return genres;
    }

    public List<String> getThemes() {
        return themes;
    }
}
