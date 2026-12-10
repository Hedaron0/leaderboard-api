package com.dsu.leaderboard;

// 409: the request is ok, but not possible right now
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
