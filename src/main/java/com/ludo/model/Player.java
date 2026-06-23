package com.ludo.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Mirrors your original Player.java.
 * BotPlayer behaviour is handled via the isBot flag
 * (mirrors BotPlayer.java extending Player).
 */
public class Player {

    private String      name;
    private PlayerColor color;
    private boolean     isBot;
    private List<Token> tokens;

    public Player() {}

    public Player(String name, PlayerColor color, boolean isBot) {
        this.name   = name;
        this.color  = color;
        this.isBot  = isBot;
        this.tokens = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            tokens.add(new Token());   // all tokens start at home
        }
    }

    // ── Getters / Setters ──────────────────

    public String      getName()              { return name; }
    public void        setName(String name)   { this.name = name; }

    public PlayerColor getColor()                   { return color; }
    public void        setColor(PlayerColor color)  { this.color = color; }

    public boolean     isBot()                { return isBot; }
    public void        setBot(boolean bot)    { this.isBot = bot; }

    public List<Token> getTokens()                    { return tokens; }
    public void        setTokens(List<Token> tokens)  { this.tokens = tokens; }

    // ── Helpers ────────────────────────────

    public boolean hasWon() {
        return tokens.stream().allMatch(Token::isFinished);
    }

    public boolean hasTokenAtHome() {
        return tokens.stream().anyMatch(Token::isAtHome);
    }

    public List<Integer> getMoveableTokenIndices(int diceValue) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            if (t.isAtHome() && diceValue == 6) {
                indices.add(i);   // can activate
            } else if (t.isOnBoard() && t.getPosition() + diceValue <= 51) {
                indices.add(i);   // can move forward
            }
        }
        return indices;
    }
}