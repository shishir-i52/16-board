package com.sixteenboard.ui;

import com.sixteenboard.logic.BoardGraph;
import com.sixteenboard.model.Board;
import com.sixteenboard.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


public final class GameScreen extends StackPane {
    private final BoardCanvas boardCanvas;
    private final PlayerPanel redPanel = new PlayerPanel(Player.PLAYER_ONE);
    private final PlayerPanel blackPanel = new PlayerPanel(Player.PLAYER_TWO);
    private final Button restartButton = new Button("Restart");
    private final Button exitButton = new Button("Exit");
    private final Button overlayRestartButton = new Button("Restart");
    private final Button overlayExitButton = new Button("Exit");
    private final Label winnerLabel = new Label();
    private final VBox winnerOverlay = new VBox(28);

    public GameScreen(BoardGraph graph, Board board) {
        getStyleClass().add("game-root");
        boardCanvas = new BoardCanvas(graph, board);

        for (Button b : new Button[]{restartButton, exitButton, overlayRestartButton, overlayExitButton}) {
            b.getStyleClass().add("game-button");
            b.setFocusTraversable(false);
        }

        HBox buttons = new HBox(18, restartButton, exitButton);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(6, 0, 14, 0));

        BorderPane layout = new BorderPane();
        layout.setCenter(boardCanvas);
        layout.setLeft(sideColumn(redPanel));
        layout.setRight(sideColumn(blackPanel));
        layout.setBottom(buttons);
        layout.setPadding(new Insets(10, 20, 0, 20));

        winnerLabel.getStyleClass().add("winner-text");
        HBox overlayButtons = new HBox(24, overlayRestartButton, overlayExitButton);
        overlayButtons.setAlignment(Pos.CENTER);
        winnerOverlay.getChildren().addAll(winnerLabel, overlayButtons);
        winnerOverlay.setAlignment(Pos.CENTER);
        winnerOverlay.getStyleClass().add("winner-overlay");
        winnerOverlay.setVisible(false);

        getChildren().addAll(layout, winnerOverlay);
    }

    private static VBox sideColumn(PlayerPanel panel) {
        VBox column = new VBox(panel);
        column.setAlignment(Pos.CENTER);
        column.setPadding(new Insets(0, 10, 0, 10));
        column.setMinWidth(250);
        return column;
    }

    public BoardCanvas board() { return boardCanvas; }

    public PlayerPanel panel(Player player) {
        return player == Player.PLAYER_ONE ? redPanel : blackPanel;
    }

    public void setOnRestart(Runnable action) {
        restartButton.setOnAction(e -> action.run());
        overlayRestartButton.setOnAction(e -> action.run());
    }

    public void setOnExit(Runnable action) {
        exitButton.setOnAction(e -> action.run());
        overlayExitButton.setOnAction(e -> action.run());
    }

    
    public void showWinner(Player winner) {
        if (winner == null) {
            winnerOverlay.setVisible(false);
        } else {
            winnerLabel.setText(winner.winnerText());
            winnerOverlay.setVisible(true);
        }
    }
}
