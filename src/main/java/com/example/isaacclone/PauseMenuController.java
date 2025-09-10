package com.example.isaacclone;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class PauseMenuController {
    @FXML
    private Button resumeButton;

    @FXML
    private Button exitButton;

    private Stage pauseStage;
    private GameController gameController;

    @FXML
    public void initialize() {
        // 继续游戏按钮事件
        resumeButton.setOnAction(e -> {
            if (pauseStage != null) {
                pauseStage.hide();
            }
            if (gameController != null) {
                gameController.resumeGame();
            }
        });

        // 退出游戏按钮事件
        exitButton.setOnAction(e -> {
            if (pauseStage != null) {
                pauseStage.close();
            }
            if (gameController != null) {
                gameController.exitGame();
            }
        });
    }

    public void setPauseStage(Stage stage) {
        this.pauseStage = stage;
    }

    public void setGameController(GameController controller) {
        this.gameController = controller;
    }
}