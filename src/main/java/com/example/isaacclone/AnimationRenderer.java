package com.example.isaacclone;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import java.util.List;

public class AnimationRenderer {
    // 动画帧间隔（默认100ms，即10帧/秒，可根据需求调整）
    private static final Duration FRAME_INTERVAL = Duration.millis(100);

    /**
     * 渲染图片列表动画
     * @param container 动画的父容器
     * @param imageList 动画帧图片列表
     * @param x 动画在容器中的X坐标
     * @param y 动画在容器中的Y坐标
     * @param width 动画显示宽度
     * @param height 动画显示高度
     * @return 生成的Timeline（可用于控制暂停、停止、循环等）
     */
    public static Timeline renderAnimation(Pane container, List<Image> imageList,
                                    double x, double y, double width, double height) {
        //初始化ImageView
        ImageView animationView = new ImageView();
        //应用位置与尺寸参数
        animationView.setLayoutX(x);
        animationView.setLayoutY(y);
        animationView.setFitWidth(width);
        animationView.setFitHeight(height);
        //防止图片拉伸变形
        animationView.setPreserveRatio(false);
        //将ImageView添加到父容器
        Platform.runLater(() -> {
            container.getChildren().add(animationView);
        });
        //初始化Timeline
        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);

        //为每个帧添加KeyFrame
        for (int i = 0; i < imageList.size(); i++) {
            int frameIndex = i; // 内部类引用需final，用局部变量中转
            // 每个KeyFrame对应一帧：时间到后更新ImageView的图片源
            KeyFrame keyFrame = new KeyFrame(
                    FRAME_INTERVAL.multiply(i), // 第i帧的触发时间（累计间隔）
                    e -> animationView.setImage(imageList.get(frameIndex)) // 切换到第i帧图片
            );
            timeline.getKeyFrames().add(keyFrame);
        }

        //启动动画（外部也可通过timeline.play()手动启动）
        timeline.play();
        return timeline;
    }
    //指定帧间隔的构造函数
    public static Timeline renderAnimation(Pane container, List<Image> imageList,
                                           double x, double y, double width, double height, Duration interval) {
        //初始化ImageView
        ImageView animationView = new ImageView();
        //应用位置与尺寸参数
        animationView.setLayoutX(x);
        animationView.setLayoutY(y);
        animationView.setFitWidth(width);
        animationView.setFitHeight(height);
        //防止图片拉伸变形
        animationView.setPreserveRatio(false);
        //将ImageView添加到父容器
        Platform.runLater(() -> {
            container.getChildren().add(animationView);
        });
        //初始化Timeline
        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);

        //为每个帧添加KeyFrame
        for (int i = 0; i < imageList.size(); i++) {
            int frameIndex = i; // 内部类引用需final，用局部变量中转
            // 每个KeyFrame对应一帧：时间到后更新ImageView的图片源
            KeyFrame keyFrame = new KeyFrame(
                    interval.multiply(i), // 第i帧的触发时间（累计间隔）
                    e -> animationView.setImage(imageList.get(frameIndex)) // 切换到第i帧图片
            );
            timeline.getKeyFrames().add(keyFrame);
        }

        //启动动画（外部也可通过timeline.play()手动启动）
        timeline.play();
        return timeline;
    }
}