package com.example.isaacclone.animation;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class AnimationRenderer {
    public static int defaultInterval = 250;
    public static double defaultIntervalLeft = 0;
    public static double defaultIntervalRight = 0;
    public static AnimationData renderAnimation(Pane container, List<Image> imageList,
                                                double x, double y, double width, double height) {
        ImageView animationView = new ImageView();
        animationView.setTranslateX(0);
        animationView.setTranslateY(0);

        // 计算父容器内边距的总偏移（左内边距 + 上内边距）
        Insets padding = container.getPadding();
        double paddingLeft = padding.getLeft();
        double paddingTop = padding.getTop();
        defaultIntervalLeft = paddingLeft;
        defaultIntervalRight = paddingLeft;
        animationView.setLayoutX(x + paddingLeft); //消除边距误差
        animationView.setLayoutY(y + paddingTop);

        animationView.setFitWidth(width);
        animationView.setFitHeight(height);
        animationView.setPreserveRatio(false);

        Platform.runLater(() -> container.getChildren().add(animationView));

        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);

            int totalFrames = imageList.size();
            AtomicInteger currentFrame = new AtomicInteger(); // 当前帧索引

            timeline = new Timeline(
                    new KeyFrame(
                            Duration.millis(defaultInterval),
                            event -> {
                                // 更新ImageView的图像为当前帧
                                animationView.setImage(imageList.get(currentFrame.get()));
                                // 切换到下一帧（循环）
                                currentFrame.set((currentFrame.get() + 1) % totalFrames);
                            }
                    ));

        return new AnimationData(timeline, animationView);
    }
    //指定帧间隔的构造函数
    public static AnimationData renderAnimation(Pane container, List<Image> imageList,
                                           double x, double y, double width, double height, int interval) {
        ImageView animationView = new ImageView();
        animationView.setTranslateX(0);
        animationView.setTranslateY(0);

        // 计算父容器内边距的总偏移（左内边距 + 上内边距）
        Insets padding = container.getPadding();
        double paddingLeft = padding.getLeft();
        double paddingTop = padding.getTop();
        defaultIntervalLeft = paddingLeft;
        defaultIntervalRight = paddingLeft;
        animationView.setLayoutX(x + paddingLeft); //消除边距误差
        animationView.setLayoutY(y + paddingTop);

        animationView.setFitWidth(width);
        animationView.setFitHeight(height);
        animationView.setPreserveRatio(false);

        Platform.runLater(() -> container.getChildren().add(animationView));

        Timeline timeline = new Timeline();
        timeline.setCycleCount(Timeline.INDEFINITE);

        int totalFrames = imageList.size();
        AtomicInteger currentFrame = new AtomicInteger(); // 当前帧索引

        timeline = new Timeline(
                new KeyFrame(
                        Duration.millis(interval),
                        event -> {
                            // 更新ImageView的图像为当前帧
                            animationView.setImage(imageList.get(currentFrame.get()));
                            // 切换到下一帧（循环）
                            currentFrame.set((currentFrame.get() + 1) % totalFrames);
                        }
                ));
        return new AnimationData(timeline, animationView);
    }
}