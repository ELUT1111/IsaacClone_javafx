package com.example.isaacclone;

import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

//未完善
    public class ResLoader {
    private static ResLoader instance;

    // 资源缓存：键为资源路径，值为加载的资源对象
    private final Map<String, Image> imageCache;       // 图片缓存
    private final Map<String, AudioClip> audioCache;   // 音频缓存

    // 资源根目录（相对于resources文件夹）
    private static final String IMAGE_ROOT = "/images/";  // 图片存放目录
    private static final String SOUND_ROOT = "/sounds/";   // 音频存放目录

    // 构造函数
    private ResLoader() {
        imageCache = new HashMap<>();
        audioCache = new HashMap<>();
    }


    public Image loadImage(String filename) {
        // 构建完整路径
        String path = IMAGE_ROOT + filename;

        // 尝试从缓存获取
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        // 新加载图片
        try {
            // 从类路径加载资源
            Image image = new Image(
                    Objects.requireNonNull(
                            getClass().getResourceAsStream(path),
                            "图片资源不存在: " + path
                    )
            );

            // 验证图片是否有效
            if (image.isError()) {
                throw new RuntimeException("图片加载失败: " + path + "，错误: " + image.getException());
            }

            // 存入缓存
            imageCache.put(path, image);
            return image;
        } catch (Exception e) {
            throw new RuntimeException("加载图片失败: " + path, e);
        }
    }
    //音频加载
    public AudioClip loadAudio(String filename) {
        String path = SOUND_ROOT + filename;

        if (audioCache.containsKey(path)) {
            return audioCache.get(path);
        }

        try {
            String url = Objects.requireNonNull(
                    getClass().getResource(path),
                    "音频资源不存在: " + path
            ).toExternalForm();

            AudioClip audio = new AudioClip(url);

            audioCache.put(path, audio);
            return audio;
        } catch (Exception e) {
            throw new RuntimeException("加载音频失败: " + path, e);
        }
    }

    // 预加载图片
    public void preloadImage(String[] imageFiles) {
        for (String file : imageFiles) {
            loadImage(file);
        }
        System.out.println("资源预加载完成，图片: " + imageFiles.length + " 个");
    }

    //清理缓存
    public void clearCache() {
        imageCache.clear();
        audioCache.clear();
        System.out.println("资源缓存已清除");
    }

    //单例
    public static synchronized ResLoader getInstance() {
        if (instance == null) {
            instance = new ResLoader();
        }
        return instance;
    }
}
