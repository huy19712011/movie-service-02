package com.example.movieservice02.util;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class IdListParser {

    public static final int MAX_IDS = 100;

    private IdListParser() {
    }

    public static List<Long> parse(String raw) {
        if (Objects.isNull(raw)) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .map(IdListParser::parseLong)
                .flatMap(Optional::stream)
                .distinct()
                .limit(MAX_IDS)
                .toList();
    }

    private static Optional<Long> parseLong(String value) {
        try {
            return Optional.of(Long.valueOf(value));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }
}
