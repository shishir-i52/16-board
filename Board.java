package com.sixteenboard.model;


public final class Board {
    
    private static final int[] BLACK_START = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 25, 26, 27, 28, 29, 30};
    
    private static final int[] RED_START = {15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 31, 32, 33, 34, 35, 36};

    private final Piece[] cells = new Piece[Position.COUNT];

    public Board() {
        setupInitialArrangement();
    }

    public Piece get(int id) { return cells[id]; }

    public boolean isEmpty(int id) { return cells[id] == null; }

    public void place(int id, Piece piece) { cells[id] = piece; }

   
    public Piece remove(int id) {
        Piece p = cells[id];
        cells[id] = null;
        return p;
    }

    public void clear() {
        java.util.Arrays.fill(cells, null);
    }

    public int count(Player player) {
        int n = 0;
        for (Piece p : cells) {
            if (p != null && p.owner() == player) n++;
        }
        return n;
    }

    public void setupInitialArrangement() {
        clear();
        for (int id : BLACK_START) cells[id] = new Piece(Player.PLAYER_TWO);
        for (int id : RED_START) cells[id] = new Piece(Player.PLAYER_ONE);
    }
}
