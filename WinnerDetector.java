package com.sixteenboard.logic;

import com.sixteenboard.model.GameState;
import com.sixteenboard.model.Player;

import java.util.Optional;

public final class WinnerDetector {
    private final MoveValidator validator;
    private final CaptureManager captures;

    public WinnerDetector(MoveValidator validator, CaptureManager captures) {
        this.validator = validator;
        this.captures = captures;
    }

    public Optional<Player> detect(GameState state) {
        for (Player p : Player.values()) {
            if (state.captured(p) >= GameState.CAPTURES_TO_WIN) return Optional.of(p);
        }
        if (state.chainPiece() >= 0) return Optional.empty(); 
        Player toMove = state.currentPlayer();
        boolean canMove = validator.hasAnySimpleMove(state.board(), toMove)
                || captures.hasAnyCapture(state.board(), toMove);
        return canMove ? Optional.empty() : Optional.of(toMove.opponent());
    }
}
