package com.ludo.model;

/**
 * Mirrors your original Token.java.
 * pos = -1  → at home base (not yet entered)
 * pos = 0–51 → on the main 52-cell track
 * pos = 999  → finished (reached center)
 */
public class Token {

    private int position;   // mirrors Token.position
    private boolean active; // mirrors Token.active

    public Token() {
        this.position = -1;
        this.active   = false;
    }

    // ── Getters / Setters ──────────────────

    public int getPosition()              { return position; }
    public void setPosition(int position) { this.position = position; }

    public boolean isActive()             { return active; }
    public void setActive(boolean active) { this.active = active; }

    // ── Helpers ────────────────────────────

    public boolean isAtHome()     { return position == -1; }
    public boolean isFinished()   { return position == 999; }
    public boolean isOnBoard()    { return position >= 0 && position < 999; }
}
