package com.sixteenboard.logic;

import com.sixteenboard.logic.BoardGraph.Jump;
import com.sixteenboard.model.GameState;
import com.sixteenboard.model.Piece;
import com.sixteenboard.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public final class TurnManager {

    /** Outcome of {@link #play(int, int)}. */
    public enum MoveResult {
       
        REJECTED,
       
        TURN_ENDED,
       
        CAPTURE_CONTINUES
    }

    private final GameState state;
    private final MoveValidator validator;
    private final CaptureManager captures;
    private final WinnerDetector winnerDetector;
    private final Random random;

    public TurnManager(GameState state, BoardGraph graph, Random random) {
        this.state = state;
        this.random = random;
        this.validator = new MoveValidator(graph);
        this.captures = new CaptureManager(graph);
        this.winnerDetector = new WinnerDetector(validator, captures);
        startNewMatch();
    }

    public void startNewMatch() {
        Player first = random.nextBoolean() ? Player.PLAYER_ONE : Player.PLAYER_TWO;
        state.reset(first);
    }

    public Player currentPlayer() { return state.currentPlayer(); }

    public boolean isSelectable(int id) {
        if (state.isOver()) return false;
        Piece piece = state.board().get(id);
        if (piece == null || piece.owner() != state.currentPlayer()) return false;
        return state.chainPiece() < 0 || state.chainPiece() == id;
    }

    public List<Integer> legalDestinations(int from) {
        List<Integer> result = new ArrayList<>();
        if (!isSelectable(from)) return result;
        if (state.chainPiece() < 0) {
            result.addAll(validator.simpleMoves(state.board(), from));
        }
        for (Jump jump : captures.capturesFrom(state.board(), from)) {
            result.add(jump.landing());
        }
        return result;
    }

    public MoveResult play(int from, int to) {
        if (!isSelectable(from)) return MoveResult.REJECTED;

        Jump jump = captures.findCapture(state.board(), from, to);
        if (jump != null) {
            captures.apply(state.board(), jump);
            state.addCapture(state.currentPlayer());
            Optional<Player> winner = winnerDetector.detect(state);
            if (winner.isPresent()) {
                state.setChainPiece(-1);
                state.setWinner(winner.get());
                return MoveResult.TURN_ENDED;
            }
            if (!captures.capturesFrom(state.board(), jump.landing()).isEmpty()) {
                state.setChainPiece(jump.landing());
                return MoveResult.CAPTURE_CONTINUES;
            }
            endTurn();
            return MoveResult.TURN_ENDED;
        }

        if (state.chainPiece() < 0
                && validator.isLegalSimpleMove(state.board(), state.currentPlayer(), from, to)) {
            Piece piece = state.board().remove(from);
            state.board().place(to, piece);
            endTurn();
            return MoveResult.TURN_ENDED;
        }
        return MoveResult.REJECTED;
    }

    private void endTurn() {
        state.setChainPiece(-1);
        state.setCurrentPlayer(state.currentPlayer().opponent());
        winnerDetector.detect(state).ifPresent(state::setWinner);
    }
}
