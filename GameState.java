package com.sixteenboard.model;


public final class GameState {
    public static final int CAPTURES_TO_WIN = 12;

    private final Board board = new Board();
    private final int[] captured = new int[2];
    private Player currentPlayer = Player.PLAYER_ONE;
    private Player winner;
    private int chainPiece = -1;

    public Board board() { return board; }

    public Player currentPlayer() { return currentPlayer; }

    public void setCurrentPlayer(Player p) { currentPlayer = p; }

    
    public int captured(Player p) { return captured[p.ordinal()]; }

    public void addCapture(Player p) { captured[p.ordinal()]++; }

    public Player winner() { return winner; }

    public void setWinner(Player p) { winner = p; }

    public boolean isOver() { return winner != null; }

    public int chainPiece() { return chainPiece; }

    public void setChainPiece(int id) { chainPiece = id; }

    public void reset(Player startingPlayer) {
        board.setupInitialArrangement();
        captured[0] = 0;
        captured[1] = 0;
        winner = null;
        chainPiece = -1;
        currentPlayer = startingPlayer;
    }
}
