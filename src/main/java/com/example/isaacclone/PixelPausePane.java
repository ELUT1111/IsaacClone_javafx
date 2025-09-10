package com.example.isaacclone;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.media.MediaPlayer;

/** 整图像素风暂停界面 */
public class PixelPausePane extends StackPane {

    private static final String PATH = "/images/panel/";

    private final Image[] frames = new Image[2];
    private final ImageView bgView = new ImageView();
    private int cursor = 0;           // 0=继续  1=退出
    private Runnable onResume;
    private Runnable onExit;

    public PixelPausePane(double containerWidth, double containerHeight) {
        // 加载贴图
        frames[0] = new Image(getClass().getResourceAsStream(PATH + "pause0_back.jpg"));
        frames[1] = new Image(getClass().getResourceAsStream(PATH + "pause1_back.jpg"));

        // 创建 ImageView，不拉伸，保持比例
        bgView.setImage(frames[0]);
        bgView.setPreserveRatio(true);
        bgView.setSmooth(false);

        // 创建一个居中的容器，统一黑边
        StackPane imageContainer = new StackPane(bgView);
        imageContainer.setStyle("-fx-background-color: black;");
        imageContainer.setPrefSize(containerWidth, containerHeight);

        // 限制 ImageView 最大尺寸，留出均匀黑边
        bgView.fitWidthProperty().bind(imageContainer.widthProperty().multiply(0.8));
        bgView.fitHeightProperty().bind(imageContainer.heightProperty().multiply(0.8));

        getChildren().add(imageContainer);

        // 键盘逻辑不变
        setFocusTraversable(true);
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DOWN || e.getCode() == KeyCode.S) {
                cursor = 1; refresh();
            } else if (e.getCode() == KeyCode.UP || e.getCode() == KeyCode.W) {
                cursor = 0; refresh();
            } else if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
                if (cursor == 0 && onResume != null) onResume.run();
                if (cursor == 1 && onExit != null) onExit.run();
            }
        });
        refresh();
    }

    private void refresh() {
        bgView.setImage(frames[cursor]);
    }

    public void setOnResume(Runnable r) { this.onResume = r; }
    public void setOnExit(Runnable r) { this.onExit = r; }

    /** 显示时自动抢焦点 */
    public void show() {
        requestFocus();
    }
}