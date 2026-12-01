package com.dsu.leaderboard;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LevelService {

    private final LevelRepository levelRepository;
    private final RunRepository runRepository;

    public LevelService(LevelRepository levelRepository, RunRepository runRepository) {
        this.levelRepository = levelRepository;
        this.runRepository = runRepository;
    }

    // P2: open = null -> all levels
    public List<Level> list(Boolean open) {
        if (open == null) {
            return levelRepository.findAllByOrderById();
        }
        return levelRepository.findByOpenOrderById(open);
    }

    public Level get(Long id) {
        return levelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("level " + id + " not found"));
    }

    @Transactional
    public Level create(String name, int maxScore, boolean open) {
        if (levelRepository.existsByName(name)) {
            throw nameTaken(name);
        }
        return levelRepository.save(new Level(name, maxScore, open));
    }

    @Transactional
    public Level update(Long id, String name, int maxScore, boolean open) {
        Level level = get(id);
        if (levelRepository.existsByNameAndIdNot(name, id)) {
            throw nameTaken(name);
        }
        level.update(name, maxScore, open);
        return level;
    }

    // P5: 409 if the level has runs
    @Transactional
    public void delete(Long id) {
        Level level = get(id);
        if (runRepository.existsByLevelId(id)) {
            throw new ConflictException("level " + id + " has runs");
        }
        levelRepository.delete(level);
    }

    private ConflictException nameTaken(String name) {
        return new ConflictException("level name \"" + name + "\" is already taken");
    }
}
