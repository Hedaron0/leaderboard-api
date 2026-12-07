package com.dsu.leaderboard;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

// whole app with MockMvc, needs MySQL with reset.sql data
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // rollback after each test
class ApiFailureTest {

    @Autowired
    private MockMvc mvc;

    // login and return "Bearer <token>" (password = name + 1234)
    private String bearer(String username) throws Exception {
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"username\": \"" + username + "\", \"password\": \"" + username + "1234\" }"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.accessToken");
    }

    // 7 failures (R7)

    @Test
    void closedLevelIs409() throws Exception { // rule A
        mvc.perform(post("/api/levels/4/runs")
                        .header("Authorization", bearer("mina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "score": 1000, "timeSeconds": 60 }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("level 4 is closed"));
    }

    @Test
    void scoreAboveMaxIs400() throws Exception { // rule B
        mvc.perform(post("/api/levels/1/runs")
                        .header("Authorization", bearer("mina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "score": 9999, "timeSeconds": 60 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("score must be between 0 and 5000 for level 1"));
    }

    @Test
    void changingAnotherPlayersRunIs403() throws Exception { // rule C
        mvc.perform(put("/api/runs/1")
                        .header("Authorization", bearer("omar"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "score": 100, "timeSeconds": 60 }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("run 1 belongs to another player"));
    }

    @Test
    void userCreatingLevelIs403() throws Exception { // rule D
        mvc.perform(post("/api/levels")
                        .header("Authorization", bearer("mina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Lava Pit", "maxScore": 3000, "open": true }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("admin role required"));
    }

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/api/runs/mine"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("login required"));
    }

    @Test
    void deleteLevelWithRunsIs409() throws Exception { // P5
        mvc.perform(delete("/api/levels/1")
                        .header("Authorization", bearer("admin")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("level 1 has runs"));
    }

    @Test
    void missingFieldIs400() throws Exception { // validation
        mvc.perform(post("/api/levels/1/runs")
                        .header("Authorization", bearer("mina"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "score": 1000 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("request has invalid fields"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("timeSeconds"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value("timeSeconds is required"));
    }

    // success cases

    @Test
    void adminCreatesLevel201() throws Exception {
        mvc.perform(post("/api/levels")
                        .header("Authorization", bearer("admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Lava Pit", "maxScore": 3000, "open": true }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Lava Pit"));
    }

    @Test
    void postRunTakesOwnerFromToken() throws Exception {
        mvc.perform(post("/api/levels/1/runs")
                        .header("Authorization", bearer("omar"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "score": 4999, "timeSeconds": 88 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.owner").value("omar"));
    }

    @Test
    void leaderboardIsHighestScoreThenFastest() throws Exception { // C2, no login needed
        mvc.perform(get("/api/levels/2/runs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].owner").value("omar"))   // 6100 in 128 s
                .andExpect(jsonPath("$[1].owner").value("mina"));  // 6100 in 140 s
    }

    @Test
    void badFilterIs400() throws Exception { // P2
        mvc.perform(get("/api/levels").param("open", "maybe"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("'open' has the wrong type"));
    }
}
