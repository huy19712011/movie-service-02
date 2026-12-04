package com.example.movieservice02.service;

import com.example.movieservice02.dto.MovieDetails;
import com.example.movieservice02.dto.MovieSummary;
import com.example.movieservice02.entity.Movie;
import com.example.movieservice02.exceptions.MovieNotFoundException;
import com.example.movieservice02.mapper.MovieMapper;
import com.example.movieservice02.repository.MovieRepository;
import com.example.movieservice02.repository.MovieSpecifications;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private static final Sort POPULAR_SORT = Sort.by(
            Sort.Order.desc("voteCount").nullsLast(),
            Sort.Order.desc("id"));

    private static final Sort LATEST_SORT = Sort.by(
            Sort.Order.desc("releaseDate").nullsLast(),
            Sort.Order.desc("id"));

    private static final Sort SEARCH_SORT = POPULAR_SORT;

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public MovieDetails findById(Long id) {
        return movieRepository.findById(id)
                .map(MovieMapper::toDetails)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    public List<MovieSummary> findBatch(List<Long> ids) {
        return movieRepository.findAllById(ids).stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> findPopular(int limit) {
        return movieRepository.findAll(PageRequest.of(0, limit, POPULAR_SORT)).getContent().stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> findLatest(int limit) {
        return movieRepository.findAll(PageRequest.of(0, limit, LATEST_SORT)).getContent().stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> search(String title, String genre, int limit) {
        Specification<Movie> spec = Specification.<Movie>where(MovieSpecifications.hasTitle(title))
                .and(MovieSpecifications.hasGenre(genre));
        return movieRepository.findAll(spec, PageRequest.of(0, limit, SEARCH_SORT)).getContent().stream()
                .map(MovieMapper::toSummary)
                .toList();
    }
}
