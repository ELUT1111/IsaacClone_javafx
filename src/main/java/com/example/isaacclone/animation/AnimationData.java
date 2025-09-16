package com.example.isaacclone.animation;

import javafx.animation.Timeline;
import javafx.scene.image.ImageView;

public class AnimationData {
    public Timeline timeline;
    public ImageView imageView;
    public AnimationData(Timeline timeline, ImageView imageView) {
        this.timeline = timeline;
        this.imageView = imageView;
    }
}