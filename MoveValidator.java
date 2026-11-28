package com.sixteenboard.logic;

import com.sixteenboard.model.Board;
import com.sixteenboard.model.Piece;
import com.sixteenboard.model.Player;
import com.sixteenboard.model.Position;

import java.util.ArrayList;
import java.util.List;

public final class MoveValidator {
    private final BoardGraph graph;

    public MoveValidator(BoardGraph graph) {
        this.graph = graph;
    }

    public List<Integer> simpleMoves(Board board, int from) {
        List<Integer> moves = new ArrayList<>();
        if (board.get(from) == null) return moves;
        for (int to : graph.neighbours(from)) {
            if (board.isEmpty(to)) moves.add(to);
        }
        return moves;
    }

    public boolean isLegalSimpleMove(Board board, Player mover, int from, int to) {
        Piece piece = board.get(from);
        return piece != null
                && piece.owner() == mover
                && graph.areConnected(from, to)
                && board.isEmpty(to);
    }

    public boolean hasAnySimpleMove(Board board, Player player) {
        for (int id = 0; id < Position.COUNT; id++) {
            Piece piece = board.get(id);
            if (piece != null && piece.owner() == player && !simpleMoves(board, id).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
