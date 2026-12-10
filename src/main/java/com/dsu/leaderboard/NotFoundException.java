package com.dsu.leaderboard;

// 404: no level or run with this id
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
