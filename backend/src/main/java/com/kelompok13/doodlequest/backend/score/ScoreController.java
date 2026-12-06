package com.kelompok13.doodlequest.backend.score;

import com.kelompok13.doodlequest.backend.security.RateLimitService;
import com.kelompok13.doodlequest.backend.user.AuthService;
import com.kelompok13.doodlequest.backend.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;
    private final AuthService authService;
    private final RateLimitService rateLimit;

    public ScoreController(
            ScoreService scoreService,
            AuthService authService,
            RateLimitService rateLimit) {

        this.scoreService = scoreService;
        this.authService = authService;
        this.rateLimit = rateLimit;
    }

    // Menyimpan skor pemain yang sedang login
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScoreResponse saveScore(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ScoreRequest request) {

        User user = authService.requireUser(authorization);

        rateLimit.checkLimit(
                "score:" + user.getId(), 20);

        return scoreService.saveScore(authorization, request);
    }

    // Mengambil seluruh riwayat skor pemain
    @GetMapping("/me")
    public List<ScoreResponse> getMyScores(
            @RequestHeader("Authorization") String authorization) {

        return scoreService.getMyScores(authorization);
    }

    // Mengambil skor tertinggi pemain
    @GetMapping("/high-score")
    public int getMyHighScore(
            @RequestHeader("Authorization") String authorization) {

        return scoreService.getMyHighScore(authorization);
    }

    // Mengambil leaderboard 10 pemain dengan skor tertinggi
    @GetMapping("/leaderboard")
    public List<ScoreResponse> getLeaderboard(
            HttpServletRequest httpRequest) {

        rateLimit.checkLimit(
                "leaderboard:" + httpRequest.getRemoteAddr(), 60);

        return scoreService.getLeaderboard();
    }
}