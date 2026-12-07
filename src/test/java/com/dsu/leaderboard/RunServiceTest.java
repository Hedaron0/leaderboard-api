package com.dsu.leaderboard;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// service tests with mocked repositories, no database
class RunServiceTest {

    private LevelRepository levelRepository;
    private RunRepository runRepository;
    private AppUserRepository userRepository;
    private LevelService levelService;
    private RunService service;

    private final Level forest = new Level("Forest 1-1", 5000, true);
    private final Level bossRush = new Level("Boss Rush", 20000, false);
    private final AppUser mina = new AppUser("mina", "hash", "USER");

    @BeforeEach
    void setUp() {
        levelRepository = mock(LevelRepository.class);
        runRepository = mock(RunRepository.class);
        userRepository = mock(AppUserRepository.class);
        levelService = new LevelService(levelRepository, runRepository);
        service = new RunService(runRepository, levelService, userRepository);
    }

    @Test
    void createSavesWithTheLoggedInOwner() {
        when(levelRepository.findById(1L)).thenReturn(Optional.of(forest));
        when(userRepository.findByUsername("mina")).thenReturn(Optional.of(mina));
        when(runRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        Run saved = service.create(1L, "mina", 4000, 90);

        assertEquals("mina", saved.getOwner().getUsername());
        assertEquals(forest, saved.getLevel());
        assertEquals(4000, saved.getScore());
    }

    @Test
    void createOnMissingLevelIs404() {
        when(levelRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException e = assertThrows(NotFoundException.class,
                () -> service.create(99L, "mina", 100, 10));
        assertEquals("level 99 not found", e.getMessage());
        verify(runRepository, never()).save(any());
    }

    @Test
    void scoreAboveMaxIsRuleB() { // 400
        when(levelRepository.findById(1L)).thenReturn(Optional.of(forest));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.create(1L, "mina", 9999, 90));
        assertTrue(e.getMessage().startsWith("score must be between 0 and 5000 for level"));
        verify(runRepository, never()).save(any());
    }

    @Test
    void closedLevelIsRuleA() { // 409
        when(levelRepository.findById(4L)).thenReturn(Optional.of(bossRush));

        assertThrows(ConflictException.class,
                () -> service.create(4L, "mina", 1000, 90));
        verify(runRepository, never()).save(any());
    }

    @Test
    void ruleBComesBeforeRuleA() { // too high on a closed level: 400, not 409
        when(levelRepository.findById(4L)).thenReturn(Optional.of(bossRush));

        assertThrows(IllegalArgumentException.class,
                () -> service.create(4L, "mina", 25000, 90));
    }

    @Test
    void anotherPlayerMayNotChangeARun() { // 403, rule C
        Run minas = new Run(forest, mina, 4000, 90);
        when(runRepository.findWithLevelAndOwner(1L)).thenReturn(Optional.of(minas));

        assertThrows(ForbiddenException.class,
                () -> service.change(1L, "omar", 4500, 80));
        assertEquals(4000, minas.getScore()); // nothing changed
    }

    @Test
    void ownerChangesScoreAndTime() {
        Run minas = new Run(forest, mina, 4000, 90);
        when(runRepository.findWithLevelAndOwner(1L)).thenReturn(Optional.of(minas));

        service.change(1L, "mina", 4500, 80);

        assertEquals(4500, minas.getScore());
        assertEquals(80, minas.getTimeSeconds());
        assertEquals(forest, minas.getLevel()); // the level stays
    }

    @Test
    void adminMayDeleteAnotherPlayersRun() {
        Run minas = new Run(forest, mina, 4000, 90);
        when(runRepository.findWithLevelAndOwner(1L)).thenReturn(Optional.of(minas));

        assertDoesNotThrow(() -> service.delete(1L, "admin", true));
        verify(runRepository).delete(minas);
    }

    @Test
    void deleteLevelWithRunsIs409() { // P5
        when(levelRepository.findById(1L)).thenReturn(Optional.of(forest));
        when(runRepository.existsByLevelId(1L)).thenReturn(true);

        ConflictException e = assertThrows(ConflictException.class, () -> levelService.delete(1L));
        assertEquals("level 1 has runs", e.getMessage());
        verify(levelRepository, never()).delete(any());
    }

    @Test
    void takenLevelNameIs409() {
        when(levelRepository.existsByName("Forest 1-1")).thenReturn(true);

        ConflictException e = assertThrows(ConflictException.class,
                () -> levelService.create("Forest 1-1", 3000, true));
        assertEquals("level name \"Forest 1-1\" is already taken", e.getMessage());
    }
}
