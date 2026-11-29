package com.sixteenboard.model;

public enum Player {
    PLAYER_ONE("Player 1", "Red"),
    PLAYER_TWO("Player 2", "Black");

    private final String name;
    private final String colourName;

    Player(String name, String colourName) {
        this.name = name;
        this.colourName = colourName;
    }

    public String displayName() { return name; }

    public String colourName() { return colourName; }

    public String label() { return name + " (" + colourName + ")"; }

    public String winnerText() { return label().toUpperCase() + " WINS!"; }

    public Player opponent() {
        return this == PLAYER_ONE ? PLAYER_TWO : PLAYER_ONE;
    }
}
