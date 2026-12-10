package com.dsu.leaderboard;

// A2 answer, expiresIn is in seconds
public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
