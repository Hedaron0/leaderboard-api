package com.dsu.leaderboard;

// 403 from the service: logged in, but this run belongs to another player (rule C)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
