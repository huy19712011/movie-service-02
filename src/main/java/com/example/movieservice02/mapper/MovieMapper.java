package com.example.movieservice02.mapper;

import com.example.movieservice02.dto.MovieDetails;
import com.example.movieservice02.dto.MovieSummary;
import com.example.movieservice02.entity.Movie;

public final class MovieMapper {

    private MovieMapper() {
    }

    public static MovieSummary toSummary(Movie movie) {
        return new MovieSummary(
                movie.getId(),
                movie.getTitle(),
                movie.getPosterPath(),
                movie.getBackdropPath(),
                movie.getVoteAverage(),
                movie.getReleaseDate(),
                movie.getGenres()
        );
    }

    public static MovieDetails toDetails(Movie movie) {
        return new MovieDetails(
                movie.getId(),
                movie.getTitle(),
                movie.getVoteAverage(),
                movie.getVoteCount(),
                movie.getReleaseDate(),
                movie.getRevenue(),
                movie.getRuntime(),
                movie.getBackdropPath(),
                movie.getBudget(),
                movie.getHomepage(),
                movie.getOverview(),
                movie.getPopularity(),
                movie.getPosterPath(),
                movie.getGenres(),
                movie.getThemes()
        );
    }
}
