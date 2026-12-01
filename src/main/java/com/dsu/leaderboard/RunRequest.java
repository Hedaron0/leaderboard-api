package com.dsu.leaderboard;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// C1 and C5. level comes from the path, owner from the token
public record RunRequest(
        @NotNull(message = "score is required")
        @Min(value = 0, message = "score must be 0 or more")
        Integer score,

        @NotNull(message = "timeSeconds is required")
        @Min(value = 1, message = "timeSeconds must be at least 1")
        Integer timeSeconds) {
}
