package com.ludo.model;

public enum PlayerColor {
    RED(0),
    GREEN(13),
    YELLOW(26),
    BLUE(39);

    /** Starting position on the 52-cell main track */
    private final int startPosition;

    PlayerColor(int startPosition) {
        this.startPosition = startPosition;
    }

    public int getStartPosition() {
        return startPosition;
    }
}