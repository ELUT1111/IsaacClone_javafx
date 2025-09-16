package com.example.isaacclone.ui;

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
    private int currentSelection = 0;  // 0=开始游戏, 1=退出游戏, 2=返回
    private Button[] menuButtonsArray;  // 存储菜单项的数组，避免与FXML中的menuButtons VBox冲突
    private final String normalStyle = "-fx-background-color: transparent; -fx-text-fill: black; -fx-font-family: \"Press Start 2P\"; -fx-font-size: 28.0; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 10, 0, 0, 0), innershadow(gaussian, rgba(255,255,255,0.3), 5, 0, 0, 0);";
    private final String selectedStyle = "-fx-background-color: transparent; -fx-text-fill: yellow; -fx-font-family: \"Press Start 2P\"; -fx-font-size: 28.0; -fx-effect: dropshadow(gaussian, rgba(255,215,0,0.7), 15, 0, 0, 0), innershadow(gaussian, rgba(255,255,255,0.3), 5, 0, 0, 0);";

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

        // 初始化按钮数组
        menuButtonsArray = new Button[]{startButton, exitButton, backButton};

        // 设置按钮事件
        startButton.setOnAction(event -> handleStartGame());
        exitButton.setOnAction(event -> handleExitGame());
        backButton.setOnAction(event -> returnToStartView());
        
        // 设置初始高亮
        highlightCurrentSelection();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
        setupKeyPressHandler();
    }

    private void setupKeyPressHandler() {
        if (stage != null) {
            // 先检查当前是否有场景
            Scene scene = stage.getScene();
            if (scene != null) {
                // 如果有场景，直接设置按键监听
                setKeyListeners(scene);
            }

            // 添加场景变化监听器，确保场景切换后也能设置按键监听
            stage.sceneProperty().addListener((observable, oldScene, newScene) -> {
                if (newScene != null) {
                    setKeyListeners(newScene);
                }
            });
        }
    }

    // 设置键盘监听器
    private void setKeyListeners(Scene scene) {
        scene.setOnKeyPressed((KeyEvent event) -> {
            // 只有当当前场景是菜单场景时才处理按键事件
            // 通过检查是否包含菜单按钮来确定当前是否为菜单界面
            if (scene.getRoot().lookupAll("#startButton").isEmpty()) {
                return; // 不是菜单界面，不处理按键事件
            }

            if (event.getCode() == KeyCode.ESCAPE) {
                returnToStartView();
            } else if (event.getCode() == KeyCode.UP || event.getCode() == KeyCode.W) {
                // 向上移动选择
                currentSelection = (currentSelection - 1 + menuButtonsArray.length) % menuButtonsArray.length;
                highlightCurrentSelection();
            } else if (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.S) {
                // 向下移动选择
                currentSelection = (currentSelection + 1) % menuButtonsArray.length;
                highlightCurrentSelection();
            } else if (event.getCode() == KeyCode.SPACE || event.getCode() == KeyCode.ENTER) {
                // 确认选择
                menuButtonsArray[currentSelection].fire();
            }
        });
        
        // 确保界面获得焦点
        if (scene.getRoot() != null) {
            scene.getRoot().setFocusTraversable(true);
            scene.getRoot().requestFocus();
        }
    }
    
    // 高亮当前选择的按钮
    private void highlightCurrentSelection() {
        for (int i = 0; i < menuButtonsArray.length; i++) {
            if (i == currentSelection) {
                menuButtonsArray[i].setStyle(selectedStyle);
            } else {
                menuButtonsArray[i].setStyle(normalStyle);
            }
        }
    }

    // 处理开始游戏
    private void handleStartGame() {
        try {
            // 加载游戏主界面
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/isaacclone/game-view.fxml"));
            Parent root = loader.load();

            // 切换场景
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("以撒的结合 复刻版 - 游戏中");
        } catch (Exception e) {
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/isaacclone/start-view.fxml"));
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
        } catch (Exception e) {
            System.err.println("加载初始界面失败: " + e.getMessage());
        }
    }
}