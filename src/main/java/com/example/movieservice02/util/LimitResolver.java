package com.example.movieservice02.util;

import java.util.Objects;

public final class LimitResolver {

    public static final int DEFAULT_LIMIT = 20;
    public static final int MAX_LIMIT = 100;

    private LimitResolver() {
    }

    public static int resolve(String raw) {
        if (Objects.isNull(raw) || raw.isBlank()) {
            return DEFAULT_LIMIT;
        }
        var trimmed = raw.trim();
        try {
            return clamp(Integer.parseInt(trimmed));
        } catch (NumberFormatException ex) {
            return trimmed.matches("\\d+") ? MAX_LIMIT : DEFAULT_LIMIT;
        }
    }

    private static int clamp(int value) {
        if (value < 1) {
            return DEFAULT_LIMIT;
        }
        return Math.min(value, MAX_LIMIT);
    }
}
