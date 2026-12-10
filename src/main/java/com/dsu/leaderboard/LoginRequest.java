package com.dsu.leaderboard;

import jakarta.validation.constraints.NotBlank;

// A2
public record LoginRequest(
        @NotBlank(message = "username is required")
        String username,

        @NotBlank(message = "password is required")
        String password) {
}
