package com.dsu.leaderboard;

import java.util.List;

import org.springframework.http.HttpStatus;

// every error has this same shape
public record ApiError(
        int status,
        String error,
        String message,
        String path,
        List<FieldMessage> fieldErrors) {

    // one wrong field, e.g. score: score is required
    public record FieldMessage(String field, String message) { }

    // HttpStatus gives the number and the name (404, Not Found)
    public static ApiError of(HttpStatus status, String message, String path, List<FieldMessage> fieldErrors) {
        return new ApiError(status.value(), status.getReasonPhrase(), message, path, fieldErrors);
    }
}
