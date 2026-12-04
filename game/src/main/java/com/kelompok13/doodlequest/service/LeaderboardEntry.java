package com.kelompok13.doodlequest.service;

public record LeaderboardEntry(
        Long id,
        String username,
        int score,
        String createdAt
) {
}
