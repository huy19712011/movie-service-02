package com.example.movieservice02.repository;

import com.example.movieservice02.entity.Movie;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;
import java.util.Objects;

public final class MovieSpecifications {

    private static final char ESCAPE_CHAR = '\\';
    private static final String GENRE_SEPARATOR = "|";

    private MovieSpecifications() {
    }

    public static Specification<Movie> hasTitle(String title) {
        return (root, query, cb) ->
                Objects.isNull(title) ? cb.conjunction() :
                cb.like(cb.lower(root.<String>get("title")), containsPattern(title), ESCAPE_CHAR);
    }

    public static Specification<Movie> hasGenre(String genre) {
        return (root, query, cb) -> {
            if (Objects.isNull(genre)) {
                return cb.conjunction();
            }
            if (genre.contains(GENRE_SEPARATOR)) {
                return cb.disjunction();
            }
            var joinedGenres = cb.function("array_to_string", String.class,
                    root.get("genres"), cb.literal(GENRE_SEPARATOR));
            return cb.like(cb.lower(joinedGenres), containsPattern(genre), ESCAPE_CHAR);
        };
    }

    private static String containsPattern(String value) {
        return "%" + escapeLike(value.toLowerCase(Locale.ROOT)) + "%";
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
