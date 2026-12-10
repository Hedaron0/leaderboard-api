package com.dsu.leaderboard;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

// only HTTP here, the rules are in RunService
@RequestMapping("api")
@RestController
public class RunController {

    private final RunService runService;

    public RunController(RunService runService) {
        this.runService = runService;
    }

    // the owner is the logged-in user (from the token)
    @Operation(summary = "C1 Post a run on a level")
    @PostMapping("/levels/{levelId}/runs")
    public ResponseEntity<RunResponse> create(@PathVariable Long levelId, @Valid @RequestBody RunRequest request,
                                              Authentication authentication) {
        Run run = runService.create(levelId, authentication.getName(), request.score(), request.timeSeconds());
        return ResponseEntity.created(URI.create("/api/runs/" + run.getId())).body(RunResponse.from(run));
    }

    // anyone can see it
    @Operation(summary = "C2 Leaderboard of a level")
    @GetMapping("/levels/{levelId}/runs")
    public List<RunResponse> leaderboard(@PathVariable Long levelId) {
        return runService.leaderboard(levelId).stream()
                .map(RunResponse::from)
                .toList();
    }

    // matched before /runs/{id}
    @Operation(summary = "C3 My runs")
    @GetMapping("/runs/mine")
    public List<RunResponse> mine(Authentication authentication) {
        return runService.findMine(authentication.getName()).stream()
                .map(RunResponse::from)
                .toList();
    }

    // 403 if it is not my run
    @Operation(summary = "C4 Get one run (owner or admin)")
    @GetMapping("/runs/{id}")
    public RunResponse findOne(@PathVariable Long id, Authentication authentication) {
        return RunResponse.from(runService.get(id, authentication.getName(), isAdmin(authentication)));
    }

    // no admin here, only the owner may change a score
    @Operation(summary = "C5 Change score and time (owner only)")
    @PutMapping("/runs/{id}")
    public RunResponse change(@PathVariable Long id, @Valid @RequestBody RunRequest request,
                              Authentication authentication) {
        return RunResponse.from(runService.change(id, authentication.getName(),
                request.score(), request.timeSeconds()));
    }

    // 204
    @Operation(summary = "C6 Delete a run (owner or admin)")
    @DeleteMapping("/runs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        runService.delete(id, authentication.getName(), isAdmin(authentication));
    }

    // the role is in the token too
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
