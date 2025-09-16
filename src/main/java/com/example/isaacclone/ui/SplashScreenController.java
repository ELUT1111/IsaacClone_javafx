package com.example.isaacclone.ui;

import com.example.isaacclone.GameController;
import com.example.isaacclone.IsaacGame;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import javafx.scene.input.KeyCode;

public class SplashScreenController {
    @FXML
    private MediaView mediaView;

    private Stage stage;
    private MediaPlayer mediaPlayer;

    @FXML
    public void initialize() {
        try {
            // 加载视频文件
            URL videoUrl = getClass().getResource("/vedio/start.mp4");
            if (videoUrl == null) {
                System.err.println("找不到视频文件: /vedio/start.mp4");
                goToStartView();
                return;
            }

            Media media = new Media(videoUrl.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaView.setMediaPlayer(mediaPlayer);

            // 设置视频自适应场景大小
            mediaPlayer.setOnReady(() -> {
                if (stage != null && stage.getScene() != null) {
                    Scene scene = stage.getScene();
                    // 获取视频的原始宽度和高度
                    double videoWidth = media.getWidth();
                    double videoHeight = media.getHeight();

                    // 获取场景的宽度和高度
                    double sceneWidth = scene.getWidth();
                    double sceneHeight = scene.getHeight();

                    // 计算缩放比例，让视频充满整个场景
                    double scale = Math.max(sceneWidth / videoWidth, sceneHeight / videoHeight);

                    // 设置MediaView的缩放比例
                    mediaView.setFitWidth(videoWidth * scale);
                    mediaView.setFitHeight(videoHeight * scale);
                    // 设置保持宽高比
                    mediaView.setPreserveRatio(true);
                }
            });



            // 设置视频结束时跳转到开始界面
            mediaPlayer.setOnEndOfMedia(this::goToStartView);

            // 设置视频播放
            mediaPlayer.play();

            // 添加键盘事件监听，按/键跳过动画
            mediaView.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.SLASH) {
                    goToStartView();
                }
            });

            // 请求焦点以捕获键盘事件
            mediaView.setFocusTraversable(true);
            mediaView.requestFocus();

        } catch (Exception e) {
            System.err.println("加载开场动画失败: " + e.getMessage());
            goToStartView();
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
        // 当舞台设置后，调整视频大小以充满场景
        if (stage.getScene() != null) {
            Scene scene = stage.getScene();
            // 添加场景级别的键盘监听，确保能捕获按键事件
            scene.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.SLASH) {
                    goToStartView();
                }
            });
            // 如果媒体播放器已准备就绪，立即调整视频大小
            if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.READY) {
                Media media = mediaPlayer.getMedia();
                // 获取视频的原始宽度和高度
                double videoWidth = media.getWidth();
                double videoHeight = media.getHeight();

                // 获取场景的宽度和高度
                double sceneWidth = scene.getWidth();
                double sceneHeight = scene.getHeight();

                // 计算缩放比例，让视频充满整个场景
                double scale = Math.max(sceneWidth / videoWidth, sceneHeight / videoHeight);

                // 设置MediaView的缩放比例
                mediaView.setFitWidth(videoWidth * scale);
                mediaView.setFitHeight(videoHeight * scale);
                // 设置保持宽高比
                mediaView.setPreserveRatio(true);
            }
        }
    }


    private void goToStartView() {
        try {
            // 停止视频播放并释放资源
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            }

            // 加载开始界面
            FXMLLoader fxmlLoader = new FXMLLoader(IsaacGame.class.getResource("/com/example/isaacclone/start-view.fxml"));
            Parent root = fxmlLoader.load();
            Scene scene = new Scene(root, GameController.sceneWidth, GameController.sceneHeight);

            // 获取控制器并设置舞台引用
            StartViewController controller = fxmlLoader.getController();
            controller.setStage(stage);

            // 切换到开始界面
            stage.setScene(scene);

        } catch (IOException e) {
            System.err.println("加载开始界面失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}