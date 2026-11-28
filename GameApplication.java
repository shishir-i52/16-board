package com.sixteenboard.ui;

import com.sixteenboard.logic.BoardGraph;
import com.sixteenboard.logic.TurnManager;
import com.sixteenboard.model.GameState;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Random;


public class GameApplication extends Application {

    @Override
    public void start(Stage stage) {
        BoardGraph graph = new BoardGraph();
        GameState state = new GameState();
        TurnManager turns = new TurnManager(state, graph, new Random());

        GameScreen screen = new GameScreen(graph, state.board());
        new GameController(state, turns, screen);

        Scene scene = new Scene(screen, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());

        stage.setTitle("16 BOARD");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(true);
        stage.show();
    }
}
