package com.dsu.leaderboard;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

// admin check (rule D) is in SecurityConfig
@RequestMapping("api/levels")
@RestController
public class LevelController {

    private final LevelService levelService;

    public LevelController(LevelService levelService) {
        this.levelService = levelService;
    }

    // ?open=true, ?open=false or no filter
    @Operation(summary = "P2 List levels")
    @GetMapping
    public List<LevelResponse> list(@RequestParam(required = false) Boolean open) {
        return levelService.list(open).stream()
                .map(LevelResponse::from)
                .toList();
    }

    // 404 if missing
    @Operation(summary = "P3 Get one level")
    @GetMapping("/{id}")
    public LevelResponse findOne(@PathVariable Long id) {
        return LevelResponse.from(levelService.get(id));
    }

    // 201 + Location of the new level
    @Operation(summary = "P1 Create a level (admin)")
    @PostMapping
    public ResponseEntity<LevelResponse> create(@Valid @RequestBody LevelRequest request) {
        Level level = levelService.create(request.name(), request.maxScore(), request.open());
        return ResponseEntity.created(URI.create("/api/levels/" + level.getId())).body(LevelResponse.from(level));
    }

    // sends all fields again, not only the changed one
    @Operation(summary = "P4 Replace a level (admin)")
    @PutMapping("/{id}")
    public LevelResponse replace(@PathVariable Long id, @Valid @RequestBody LevelRequest request) {
        return LevelResponse.from(levelService.update(id, request.name(), request.maxScore(), request.open()));
    }

    // 204, nothing to return
    @Operation(summary = "P5 Delete a level (admin)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        levelService.delete(id);
    }
}
