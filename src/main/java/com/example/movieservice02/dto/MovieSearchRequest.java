package com.example.movieservice02.dto;

import jakarta.validation.constraints.AssertTrue;

import java.util.Objects;

public record MovieSearchRequest(String title,
                                 String genre,
                                 String limit) {

    public MovieSearchRequest {
        title = normalize(title);
        genre = normalize(genre);
    }

    @AssertTrue(message = "At least one of title or genre is required")
    public boolean isAtLeastOnePresent() {
        return Objects.nonNull(title) || Objects.nonNull(genre);
    }

    private static String normalize(String value) {
        return Objects.isNull(value) || value.isBlank() ? null : value.trim();
    }
}
