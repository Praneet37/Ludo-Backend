package com.ludo.model;

import java.util.List;

/**
 * Full game session state — serialized to JSON and returned to the frontend.
 * The frontend renders exactly what this object describes.
 */
public class GameState {

    private String       gameId;
    private List<Player> players;
    private int          currentTurn;   // index into players[]
    private Integer      lastRoll;      // null if not rolled yet this turn
    private List<Integer> validMoves;   // token indices the current player can move
    private boolean      rolled;        // has the current player rolled yet?
    private boolean      gameOver;
    private String       winner;        // player name, or null
    private String       message;       // human-readable status for the banner

    // ── Getters / Setters ──────────────────

    public String       getGameId()                     { return gameId; }
    public void         setGameId(String gameId)        { this.gameId = gameId; }

    public List<Player> getPlayers()                    { return players; }
    public void         setPlayers(List<Player> p)      { this.players = p; }

    public int          getCurrentTurn()                { return currentTurn; }
    public void         setCurrentTurn(int t)           { this.currentTurn = t; }

    public Integer      getLastRoll()                   { return lastRoll; }
    public void         setLastRoll(Integer r)          { this.lastRoll = r; }

    public List<Integer> getValidMoves()                { return validMoves; }
    public void          setValidMoves(List<Integer> v) { this.validMoves = v; }

    public boolean      isRolled()                      { return rolled; }
    public void         setRolled(boolean r)            { this.rolled = r; }

    public boolean      isGameOver()                    { return gameOver; }
    public void         setGameOver(boolean g)          { this.gameOver = g; }

    public String       getWinner()                     { return winner; }
    public void         setWinner(String w)             { this.winner = w; }

    public String       getMessage()                    { return message; }
    public void         setMessage(String m)            { this.message = m; }
}