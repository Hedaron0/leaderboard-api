package com.dsu.leaderboard;

import java.time.LocalDateTime;

// what the client sees of a run
public record RunResponse(
        Long id,
        Long levelId,
        String levelName,
        String owner,
        int score,
        int timeSeconds,
        LocalDateTime createdAt) {

    // only the username, AppUser has the password hash
    public static RunResponse from(Run run) {
        return new RunResponse(run.getId(), run.getLevel().getId(), run.getLevel().getName(),
                run.getOwner().getUsername(), run.getScore(), run.getTimeSeconds(), run.getCreatedAt());
    }
}
