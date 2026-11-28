package com.sixteenboard.ui;

import com.sixteenboard.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public final class PlayerPanel extends VBox {
    private final Label countLabel = new Label("0");

    public PlayerPanel(Player player) {
        getStyleClass().addAll("player-panel", player == Player.PLAYER_ONE ? "red-panel" : "black-panel");
        setAlignment(Pos.CENTER);
        setSpacing(6);
        setPadding(new Insets(22, 28, 22, 28));
        setMinWidth(210);
        setMaxHeight(USE_PREF_SIZE);

        Label name = new Label(player.label());
        name.getStyleClass().add("player-name");
        Label caption = new Label("Captured");
        caption.getStyleClass().add("player-caption");
        countLabel.getStyleClass().add("player-count");
        getChildren().addAll(name, caption, countLabel);
    }

    public void setCaptured(int count) {
        countLabel.setText(Integer.toString(count));
    }

    public void setActive(boolean active) {
        if (active) {
            if (!getStyleClass().contains("active")) getStyleClass().add("active");
        } else {
            getStyleClass().remove("active");
        }
    }
}
