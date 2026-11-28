package com.sixteenboard.ui;

import com.sixteenboard.logic.TurnManager;
import com.sixteenboard.logic.TurnManager.MoveResult;
import com.sixteenboard.model.GameState;
import com.sixteenboard.model.Player;
import javafx.application.Platform;

import java.util.HashSet;
import java.util.Set;


public final class GameController {
    private final GameState state;
    private final TurnManager turns;
    private final GameScreen screen;

    private int selected = -1;
    private Set<Integer> destinations = Set.of();

    public GameController(GameState state, TurnManager turns, GameScreen screen) {
        this.state = state;
        this.turns = turns;
        this.screen = screen;

        screen.board().setOnPositionClicked(this::onPositionClicked);
        screen.setOnRestart(this::restart);
        screen.setOnExit(Platform::exit);
        refresh();
    }

    private void onPositionClicked(int id) {
        if (state.isOver()) return;

        if (selected >= 0 && destinations.contains(id)) {
            MoveResult result = turns.play(selected, id);
            if (result == MoveResult.CAPTURE_CONTINUES) {
                select(id); 
            } else {
                clearSelection();
            }
        } else if (turns.isSelectable(id)) {
            select(id);
        }
        refresh();
    }

    private void select(int id) {
        selected = id;
        destinations = new HashSet<>(turns.legalDestinations(id));
    }

    private void clearSelection() {
        selected = -1;
        destinations = Set.of();
    }

    private void restart() {
        turns.startNewMatch();
        clearSelection();
        refresh();
    }

    private void refresh() {
        screen.board().setSelection(selected, destinations);
        screen.board().redraw();
        for (Player p : Player.values()) {
            screen.panel(p).setCaptured(state.captured(p));
            screen.panel(p).setActive(!state.isOver() && state.currentPlayer() == p);
        }
        screen.showWinner(state.winner());
    }
}
