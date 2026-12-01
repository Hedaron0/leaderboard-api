package com.dsu.leaderboard;

public record LevelResponse(Long id, String name, int maxScore, boolean open) {

    public static LevelResponse from(Level level) {
        return new LevelResponse(level.getId(), level.getName(), level.getMaxScore(), level.isOpen());
    }
}
