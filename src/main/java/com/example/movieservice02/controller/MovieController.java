package com.example.movieservice02.controller;

import com.example.movieservice02.dto.MovieDetails;
import com.example.movieservice02.dto.MovieSearchRequest;
import com.example.movieservice02.dto.MovieSummary;
import com.example.movieservice02.service.MovieService;
import com.example.movieservice02.util.IdListParser;
import com.example.movieservice02.util.LimitResolver;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping("/{id}")
    public MovieDetails getById(@PathVariable Long id) {
        return movieService.findById(id);
    }

    @GetMapping("/batch")
    public List<MovieSummary> batch(@RequestParam(required = false) String ids) {
        return movieService.findBatch(IdListParser.parse(ids));
    }

    @GetMapping("/popular")
    public List<MovieSummary> popular(@RequestParam(required = false) String limit) {
        return movieService.findPopular(LimitResolver.resolve(limit));
    }

    @GetMapping("/latest")
    public List<MovieSummary> latest(@RequestParam(required = false) String limit) {
        return movieService.findLatest(LimitResolver.resolve(limit));
    }

    @GetMapping("/search")
    public List<MovieSummary> search(@Valid MovieSearchRequest request) {
        return movieService.search(request.title(), request.genre(), LimitResolver.resolve(request.limit()));
    }
}
