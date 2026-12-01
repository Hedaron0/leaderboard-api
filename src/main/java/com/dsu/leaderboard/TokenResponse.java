package com.dsu.leaderboard;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
