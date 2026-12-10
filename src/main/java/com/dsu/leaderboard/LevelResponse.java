package com.dsu.leaderboard;

// what the client sees of a level
public record LevelResponse(Long id, String name, int maxScore, boolean open) {

    public static LevelResponse from(Level level) {
        return new LevelResponse(level.getId(), level.getName(), level.getMaxScore(), level.isOpen());
    }
}
