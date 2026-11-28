package com.sixteenboard.logic;

import com.sixteenboard.logic.BoardGraph.Jump;
import com.sixteenboard.model.Board;
import com.sixteenboard.model.Piece;
import com.sixteenboard.model.Player;
import com.sixteenboard.model.Position;

import java.util.ArrayList;
import java.util.List;

public final class CaptureManager {
    private final BoardGraph graph;

    public CaptureManager(BoardGraph graph) {
        this.graph = graph;
    }

    
    public List<Jump> capturesFrom(Board board, int from) {
        List<Jump> result = new ArrayList<>();
        Piece mover = board.get(from);
        if (mover == null) return result;
        for (Jump jump : graph.jumpsFrom(from)) {
            Piece victim = board.get(jump.over());
            if (victim != null && victim.owner() != mover.owner() && board.isEmpty(jump.landing())) {
                result.add(jump);
            }
        }
        return result;
    }

    public Jump findCapture(Board board, int from, int to) {
        for (Jump jump : capturesFrom(board, from)) {
            if (jump.landing() == to) return jump;
        }
        return null;
    }

    public boolean hasAnyCapture(Board board, Player player) {
        for (int id = 0; id < Position.COUNT; id++) {
            Piece piece = board.get(id);
            if (piece != null && piece.owner() == player && !capturesFrom(board, id).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public Piece apply(Board board, Jump jump) {
        Piece captured = board.remove(jump.over());
        Piece mover = board.remove(jump.from());
        board.place(jump.landing(), mover);
        return captured;
    }
}
