package com.ludo.model;

import java.util.Random;

/**
 * Mirrors your original Dice.java.
 */
public class Dice {

    private static final Random random = new Random();

    public int roll() {
        return random.nextInt(6) + 1;
    }
}