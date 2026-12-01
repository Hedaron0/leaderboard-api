package com.dsu.leaderboard;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// P1 and P4
public record LevelRequest(
        @NotBlank(message = "name is required")
        @Size(max = 50, message = "name must be at most 50 characters")
        String name,

        @NotNull(message = "maxScore is required")
        @Min(value = 100, message = "maxScore must be between 100 and 100000")
        @Max(value = 100000, message = "maxScore must be between 100 and 100000")
        Integer maxScore,

        @NotNull(message = "open is required")
        Boolean open) {
}
