package com.dsu.leaderboard;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// rules A, B, C are checked here
// order for C1 and C5: 400 (@Valid) -> 404 -> 403 -> rule B (400) -> rule A (409)
@Service
public class RunService {

    private final RunRepository runRepository;
    private final LevelService levelService;
    private final AppUserRepository userRepository;

    public RunService(RunRepository runRepository, LevelService levelService, AppUserRepository userRepository) {
        this.runRepository = runRepository;
        this.levelService = levelService;
        this.userRepository = userRepository;
    }

    // C2: first check that the level exists (404)
    public List<Run> leaderboard(Long levelId) {
        levelService.get(levelId);
        return runRepository.findLeaderboard(levelId);
    }

    // C3
    public List<Run> findMine(String username) {
        return runRepository.findMine(username);
    }

    // C4: owner or admin
    public Run get(Long id, String username, boolean admin) {
        Run run = find(id);
        checkOwner(run, username, admin);
        return run;
    }

    // C1: find the level, check the rules, save
    @Transactional
    public Run create(Long levelId, String username, int score, int timeSeconds) {
        Level level = levelService.get(levelId);
        checkRules(level, score);
        // username comes from the token, not from the body
        AppUser owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("user " + username + " not found"));
        return runRepository.save(new Run(level, owner, score, timeSeconds));
    }

    // C5: only the owner (admin also gets 403)
    @Transactional
    public Run change(Long id, String username, int score, int timeSeconds) {
        Run run = find(id);
        checkOwner(run, username, false);
        checkRules(run.getLevel(), score);
        run.change(score, timeSeconds);
        return run;
    }

    // C6: owner or admin
    @Transactional
    public void delete(Long id, String username, boolean admin) {
        Run run = find(id);
        checkOwner(run, username, admin);
        runRepository.delete(run);
    }

    // B first, then A
    private void checkRules(Level level, int score) {
        // rule B: score too high -> 400
        if (score > level.getMaxScore()) {
            throw new IllegalArgumentException("score must be between 0 and " + level.getMaxScore()
                    + " for level " + level.getId());
        }
        // rule A: level is closed -> 409
        if (!level.isOpen()) {
            throw new ConflictException("level " + level.getId() + " is closed");
        }
    }

    // 404 if there is no such run
    private Run find(Long id) {
        return runRepository.findWithLevelAndOwner(id)
                .orElseThrow(() -> new NotFoundException("run " + id + " not found"));
    }

    // rule C: not your run -> 403
    private void checkOwner(Run run, String username, boolean admin) {
        if (!admin && !run.isOwnedBy(username)) {
            throw new ForbiddenException("run " + run.getId() + " belongs to another player");
        }
    }
}
