package com.ludo.service;

import com.ludo.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core game logic — mirrors and extends Game.java.
 * All state lives in-memory per gameId.
 */
@Service
public class GameService {

    private final Map<String, GameState> games = new ConcurrentHashMap<>();
    private final Dice dice = new Dice();

    // ── Create new game ─────────────────────────────────────────────────────

    public GameState createGame() {
        String gameId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        List<Player> players = List.of(
            new Player("You",   PlayerColor.RED,    false),
            new Player("Bot-1", PlayerColor.GREEN,  true),
            new Player("Bot-2", PlayerColor.YELLOW, true),
            new Player("Bot-3", PlayerColor.BLUE,   true)
        );

        GameState state = new GameState();
        state.setGameId(gameId);
        state.setPlayers(new ArrayList<>(players));
        state.setCurrentTurn(0);
        state.setRolled(false);
        state.setGameOver(false);
        state.setValidMoves(Collections.emptyList());
        state.setMessage("Your turn — roll the dice!");

        games.put(gameId, state);
        return state;
    }

    // ── Get game state ──────────────────────────────────────────────────────

    public GameState getState(String gameId) {
        GameState state = games.get(gameId);
        if (state == null) throw new NoSuchElementException("Game not found: " + gameId);
        return state;
    }

    // ── Roll dice ───────────────────────────────────────────────────────────

    public GameState roll(String gameId) {
        GameState state = getState(gameId);

        if (state.isGameOver())  throw new IllegalStateException("Game is over.");
        if (state.isRolled())    throw new IllegalStateException("Already rolled this turn.");

        Player current = currentPlayer(state);
        if (current.isBot())     throw new IllegalStateException("Not your turn.");

        int result = dice.roll();
        applyRoll(state, result);
        return state;
    }

    // ── Move a token ────────────────────────────────────────────────────────

    public GameState move(String gameId, int tokenIndex) {
        GameState state = getState(gameId);

        if (state.isGameOver())  throw new IllegalStateException("Game is over.");
        if (!state.isRolled())   throw new IllegalStateException("Roll the dice first.");

        Player current = currentPlayer(state);
        if (current.isBot())     throw new IllegalStateException("Not your turn.");

        if (!state.getValidMoves().contains(tokenIndex)) {
            throw new IllegalArgumentException("Token " + tokenIndex + " is not a valid move.");
        }

        applyMove(state, current, tokenIndex, state.getLastRoll());

        if (!state.isGameOver()) {
            advanceTurn(state);
            runBotTurns(state);
        }

        return state;
    }

    // ── Internal: apply a dice roll to game state ───────────────────────────

    private void applyRoll(GameState state, int result) {
        state.setLastRoll(result);
        state.setRolled(true);

        Player current = currentPlayer(state);
        List<Integer> valid = current.getMoveableTokenIndices(result);
        state.setValidMoves(valid);

        if (valid.isEmpty()) {
            state.setMessage(current.getName() + " rolled " + result + " — no valid moves, skipping.");
        } else if (result == 6 && current.hasTokenAtHome()) {
            state.setMessage("You rolled a 6! Click a token to enter the board or move.");
        } else {
            state.setMessage("You rolled " + result + " — click a token to move.");
        }
    }

    // ── Internal: apply a token move ────────────────────────────────────────

    private void applyMove(GameState state, Player player, int tokenIndex, int diceValue) {
        Token token = player.getTokens().get(tokenIndex);

        if (token.isAtHome()) {
            // Activate token — place it at player's start position
            token.setPosition(player.getColor().getStartPosition());
            token.setActive(true);
        } else {
            int next = token.getPosition() + diceValue;
            if (next >= 51) {
                token.setPosition(999);   // reached center — finished
            } else {
                token.setPosition(next);
            }
        }

        // Check win
        if (player.hasWon()) {
            state.setGameOver(true);
            state.setWinner(player.getName());
            state.setMessage("🏆 " + player.getName() + " wins!");
        }
    }

    // ── Internal: advance to next player ────────────────────────────────────

    private void advanceTurn(GameState state) {
        int next = (state.getCurrentTurn() + 1) % 4;
        state.setCurrentTurn(next);
        state.setRolled(false);
        state.setLastRoll(null);
        state.setValidMoves(Collections.emptyList());

        Player nextPlayer = state.getPlayers().get(next);
        if (!nextPlayer.isBot()) {
            state.setMessage("Your turn — roll the dice!");
        }
    }

    // ── Internal: auto-play all consecutive bot turns ───────────────────────

    private void runBotTurns(GameState state) {
        // Keep going while the current player is a bot and game isn't over
        while (!state.isGameOver() && currentPlayer(state).isBot()) {
            Player bot = currentPlayer(state);

            int result = dice.roll();
            state.setLastRoll(result);
            state.setRolled(true);

            List<Integer> valid = bot.getMoveableTokenIndices(result);

            if (valid.isEmpty()) {
                // No moves — skip turn
                advanceTurn(state);
                continue;
            }

            // Bot strategy (mirrors BotPlayer): activate if possible, else move furthest token
            int chosen;
            boolean canActivate = result == 6 && bot.hasTokenAtHome();

            if (canActivate) {
                // Find first home token
                chosen = valid.stream()
                    .filter(i -> bot.getTokens().get(i).isAtHome())
                    .findFirst()
                    .orElse(valid.get(0));
            } else {
                // Move the token that is furthest along the track
                chosen = valid.stream()
                    .max(Comparator.comparingInt(i -> bot.getTokens().get(i).getPosition()))
                    .orElse(valid.get(0));
            }

            applyMove(state, bot, chosen, result);

            if (!state.isGameOver()) {
                advanceTurn(state);
            }
        }
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private Player currentPlayer(GameState state) {
        return state.getPlayers().get(state.getCurrentTurn());
    }
}