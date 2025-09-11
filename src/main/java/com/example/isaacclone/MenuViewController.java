package com.example.isaacclone;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.io.IOException;

public class MenuViewController {
    @FXML
    private ImageView backgroundImage;

    @FXML
    private Button startButton;

    @FXML
    private Button exitButton;

    @FXML
    private Button backButton;

    private Stage stage;

    @FXML
    public void initialize() {
        // 加载自定义字体
        try {
            // 检查资源是否存在
            if (getClass().getResourceAsStream("/PressStart2P-1.ttf") != null) {
                Font.loadFont(getClass().getResourceAsStream("/PressStart2P-1.ttf"), 24);
                System.out.println("成功加载PressStart2P字体");
            } else {
                System.out.println("PressStart2P字体文件不存在，使用默认字体");
            }
        } catch (Exception e) {
            System.err.println("无法加载自定义字体: " + e.getMessage());
            // 设置备用字体方案
            System.out.println("使用系统字体作为替代");
        }
        // 加载背景图片
        try {
            // 尝试从menu文件夹加载背景图，如果不存在则使用panel文件夹的图片
            Image menuBg = null;
            try {
                menuBg = new Image(getClass().getResourceAsStream("/images/panel/menu.jpg"));
            } catch (Exception e) {
                System.out.println("menu文件夹图片不存在，使用panel文件夹图片");
                menuBg = new Image(getClass().getResourceAsStream("/images/panel/begin0.jpg"));
            }
            backgroundImage.setImage(menuBg);
        } catch (Exception e) {
            System.err.println("加载菜单背景图片失败: " + e.getMessage());
        }

        // 设置按钮事件
        startButton.setOnAction(event -> handleStartGame());
        exitButton.setOnAction(event -> handleExitGame());
        backButton.setOnAction(event -> returnToStartView());
    }

    public void setStage(Stage stage) {
        this.stage = stage;
       // 设置ESC键返回初始界面
//        setupKeyPressHandler();
    }

    private void setupKeyPressHandler() {
        if (stage != null) {
            // 先检查当前是否有场景
            Scene scene = stage.getScene();
            if (scene != null) {
                // 如果有场景，直接设置按键监听
                setEscKeyListener(scene);
            }

            // 添加场景变化监听器，确保场景切换后也能设置按键监听
            stage.sceneProperty().addListener((observable, oldScene, newScene) -> {
                if (newScene != null) {
                    setEscKeyListener(newScene);
                }
            });
        }
    }

    // 单独的方法用于设置ESC键监听
    private void setEscKeyListener(Scene scene) {
        scene.setOnKeyPressed((KeyEvent event) -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                returnToStartView();
            }
        });
    }

    // 处理开始游戏
    private void handleStartGame() {
        try {
            // 加载游戏主界面
            FXMLLoader loader = new FXMLLoader(getClass().getResource("game-view.fxml"));
            Parent root = loader.load();

            // 切换场景
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("以撒的结合 复刻版 - 游戏中");
        } catch (IOException e) {
            System.err.println("加载游戏界面失败: " + e.getMessage());
        }
    }

    // 处理退出游戏
    private void handleExitGame() {
        if (stage != null) {
            stage.close();
        } else {
            System.exit(0);
        }
    }

    // 返回初始界面
    private void returnToStartView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("start-view.fxml"));
            Parent root = loader.load();

            // 获取控制器并设置舞台引用
            StartViewController controller = loader.getController();
            controller.setStage(stage);

            // 重置游戏状态
            controller.resetGameState();

            // 切换场景
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("以撒的结合 复刻版");
        } catch (IOException e) {
            System.err.println("加载初始界面失败: " + e.getMessage());
        }
    }
}
