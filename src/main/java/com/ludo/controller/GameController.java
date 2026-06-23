package com.ludo.controller;

import com.ludo.dto.MoveRequest;
import com.ludo.model.GameState;
import com.ludo.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    // POST /api/game/new
    // Start a brand-new game. Returns the initial GameState.
    @PostMapping("/new")
    public ResponseEntity<GameState> newGame() {
        return ResponseEntity.ok(gameService.createGame());
    }

    // GET /api/game/{id}
    // Fetch current state — useful on page reload.
    @GetMapping("/{id}")
    public ResponseEntity<GameState> getState(@PathVariable String id) {
        return ResponseEntity.ok(gameService.getState(id.toUpperCase()));
    }

    // POST /api/game/{id}/roll
    // Human player rolls the dice. Bots do NOT call this.
    @PostMapping("/{id}/roll")
    public ResponseEntity<GameState> roll(@PathVariable String id) {
        return ResponseEntity.ok(gameService.roll(id.toUpperCase()));
    }

    // POST /api/game/{id}/move
    // Human player moves a specific token.
    // Body: { "tokenIndex": 0 }
    @PostMapping("/{id}/move")
    public ResponseEntity<GameState> move(
            @PathVariable String id,
            @Valid @RequestBody MoveRequest request) {
        return ResponseEntity.ok(gameService.move(id.toUpperCase(), request.getTokenIndex()));
    }

    // ── Error handling ──────────────────────────────────────────────────────

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}