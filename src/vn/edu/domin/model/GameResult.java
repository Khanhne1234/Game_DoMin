package vn.edu.domin.model;

import java.time.LocalDateTime;

public record GameResult(
        String username,
        Difficulty difficulty,
        boolean won,
        long durationMillis,
        LocalDateTime playedAt) {}
