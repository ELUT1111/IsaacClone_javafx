package com.example.isaacclone;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.net.URL;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class StartViewController {
    @FXML
    private ImageView backgroundImage1;

    @FXML
    private ImageView backgroundImage2;

    private Stage stage;
    private Timeline backgroundAnimation;
    private boolean isFirstImageVisible = true;
    private boolean isAnimating = false;
    private boolean gameStarted = false;
    private MediaPlayer backgroundMusicPlayer; // 背景音乐播放器

    // 初始化方法，加载图片资源和设置动画
    @FXML
    public void initialize() {
        // 加载背景图片
        try {
            Image image1 = new Image(getClass().getResourceAsStream("/images/panel/begin0.jpg"));
            Image image2 = new Image(getClass().getResourceAsStream("/images/panel/begin1.jpg"));

            backgroundImage1.setImage(image1);
            backgroundImage2.setImage(image2);
        } catch (Exception e) {
            System.err.println("加载背景图片失败: " + e.getMessage());
        }

        // 播放背景音乐
        playBackgroundMusic();

        // 设置场景的按键事件监听
        setupKeyPressHandler();

        // 开始背景图片循环动画
        startBackgroundAnimation();
    }

    // 设置舞台引用
    public void setStage(Stage stage) {
        this.stage = stage;
        // 再次设置按键事件监听，确保绑定到正确的舞台
        setupKeyPressHandler();
    }

    // 播放背景音乐的方法
    private void playBackgroundMusic() {
        try {
            // 获取背景音乐资源
            URL musicUrl = getClass().getResource("/sounds/menu.mp3");
            if (musicUrl != null) {
                System.out.println("成功找到背景音乐文件: " + musicUrl.toExternalForm());
                Media backgroundMusic = new Media(musicUrl.toExternalForm());
                backgroundMusicPlayer = new MediaPlayer(backgroundMusic);

                // 设置背景音乐循环播放
                backgroundMusicPlayer.setOnEndOfMedia(() -> {
                    System.out.println("背景音乐播放完毕，重新开始播放");
                    backgroundMusicPlayer.seek(Duration.ZERO);
                    backgroundMusicPlayer.play();
                });

                // 添加状态变化监听
                backgroundMusicPlayer.statusProperty().addListener((observable, oldStatus, newStatus) -> {
                    System.out.println("背景音乐状态变化: " + oldStatus + " -> " + newStatus);
                });

                // 播放背景音乐
                backgroundMusicPlayer.play();
                System.out.println("开始播放背景音乐");
            } else {
                System.err.println("找不到背景音乐文件: /sounds/menu.mp3");
            }
        } catch (Exception e) {
            System.err.println("播放背景音乐失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 设置按键按下事件处理
    private void setupKeyPressHandler() {
        Scene scene = null;
        if (stage != null) {
            scene = stage.getScene();
        }
        if (scene == null && backgroundImage1 != null) {
            scene = backgroundImage1.getScene();
        }

        if (scene != null) {
            // 只设置一次按键监听
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.SPACE && !gameStarted) {
                    gameStarted = true;
                    handleStartGame();
                }
            });
        } else if (backgroundImage1 != null) {
            // 确保在场景设置后添加按键监听
            backgroundImage1.sceneProperty().addListener((observable, oldScene, newScene) -> {
                if (newScene != null) {
                    setupKeyPressHandler();
                }
            });
        }
    }

    // 开始背景图片循环动画 - 加快播放速度
    private void startBackgroundAnimation() {
        if (backgroundAnimation != null) {
            backgroundAnimation.stop();
        }

        // 创建时间线，设置切换间隔0.5秒
        backgroundAnimation = new Timeline(new KeyFrame(Duration.seconds(0.3), event -> {
            if (gameStarted) {
                // 如果游戏已开始，停止动画
                backgroundAnimation.stop();
                return;
            }

            if (!isAnimating) {
                crossFadeBackgrounds();
            }
        }));

        backgroundAnimation.setCycleCount(Timeline.INDEFINITE);
        backgroundAnimation.play();
    }

    // 交叉淡入淡出效果切换背景 - 加快过渡速度
    private void crossFadeBackgrounds() {
        isAnimating = true;

        // 创建淡入淡出动画时间线
        Timeline fadeTimeline = new Timeline();
        // 设置淡入淡出持续时间0.01秒   ->优化以减少中间闪光时间
        Duration duration = Duration.seconds(0.01);

        // 创建关键帧来处理淡入淡出
        fadeTimeline.getKeyFrames().addAll(
                new KeyFrame(Duration.ZERO,
                        e -> {
                            // 开始时设置初始透明度
                            if (isFirstImageVisible) {
                                backgroundImage1.setOpacity(1.0);
                                backgroundImage2.setOpacity(0.0);
                            } else {
                                backgroundImage1.setOpacity(0.0);
                                backgroundImage2.setOpacity(1.0);
                            }
                        }),
                new KeyFrame(duration,
                        e -> {
                            // 结束时切换图片可见性
                            isFirstImageVisible = !isFirstImageVisible;
                            isAnimating = false;
                        })
        );

        // 设置中间点的透明度变化
        fadeTimeline.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            double progress = newTime.toMillis() / duration.toMillis();
            if (progress > 1) progress = 1;

            if (isFirstImageVisible) {
                backgroundImage1.setOpacity(1 - progress);
                backgroundImage2.setOpacity(progress);
            } else {
                backgroundImage1.setOpacity(progress);
                backgroundImage2.setOpacity(1 - progress);
            }
        });

        fadeTimeline.play();
    }

    // 处理开始游戏逻辑
    private void handleStartGame() {
        // 停止背景音乐
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.stop();
            backgroundMusicPlayer.dispose();
        }

        if (backgroundAnimation != null) {
            backgroundAnimation.stop();
        }

        try {
            // 加载游戏主界面
            FXMLLoader loader = new FXMLLoader(getClass().getResource("game-view.fxml"));
            Parent root = loader.load();

            // 切换场景
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("以撒的结合 复刻版");
        } catch (IOException e) {
            System.err.println("加载游戏主界面失败: " + e.getMessage());
            // 创建错误对话框
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("加载错误");
            alert.setHeaderText("无法加载游戏主界面");
            alert.setContentText("错误信息: " + e.getMessage() + "\n请检查游戏文件是否完整。");
            alert.initOwner(stage); // 设置对话框的所有者为当前舞台
            alert.showAndWait(); // 显示对话框并等待用户关闭
        }
    }
}