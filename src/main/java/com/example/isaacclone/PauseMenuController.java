package com.example.isaacclone;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class PauseMenuController {

    @FXML private Button resumeButton;
    @FXML private Button exitButton;

    private Stage pauseStage;
    private GameController gameController;

    @FXML
    public void initialize() {

        // 按钮事件
        resumeButton.setOnAction(e -> {
            if (pauseStage != null) pauseStage.hide();
            if (gameController != null) gameController.resumeGame();
        });

        exitButton.setOnAction(e -> {
            if (gameController != null) gameController.exitGame();
        });

        // 悬停变白
        resumeButton.setOnMouseEntered(e ->
                resumeButton.setStyle("-fx-font-family: Monospaced; -fx-font-size: 18px; -fx-text-fill: #ffffff; -fx-background-color: transparent;"));
        resumeButton.setOnMouseExited(e ->
                resumeButton.setStyle("-fx-font-family: Monospaced; -fx-font-size: 18px; -fx-text-fill: #bbbbbb; -fx-background-color: transparent;"));

        exitButton.setOnMouseEntered(e ->
                exitButton.setStyle("-fx-font-family: Monospaced; -fx-font-size: 18px; -fx-text-fill: #ffffff; -fx-background-color: transparent;"));
        exitButton.setOnMouseExited(e ->
                exitButton.setStyle("-fx-font-family: Monospaced; -fx-font-size: 18px; -fx-text-fill: #bbbbbb; -fx-background-color: transparent;"));

    }

    public void setPauseStage(Stage stage) {
        this.pauseStage = stage;
    }

    public void setGameController(GameController controller) {
        this.gameController = controller;
    }
}