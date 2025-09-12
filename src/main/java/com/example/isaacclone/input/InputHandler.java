package com.example.isaacclone.input;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InputHandler {
    // 定义游戏中使用的按键（新增射击方向键）
    public enum Key {
        UP, DOWN, LEFT, RIGHT,
        SHOOT_UP, SHOOT_DOWN, SHOOT_LEFT, SHOOT_RIGHT, // 射击方向键
        NEXT_ROOM, PAUSE, RESTART, MAP_TOGGLE, BACK_MENU // 添加 SPACE
    }

    // 按键状态映射（是否按下）
    private Map<Key, Boolean> keyStates;

    // 按键与KeyCode的映射（可自定义键位）
    private Map<Key, KeyCode> keyMap;

    public InputHandler() {
        // 初始化按键状态
        keyStates = new ConcurrentHashMap<>(); // 替换 HashMap
        for (Key key : Key.values()) {
            keyStates.put(key, false);
        }

        // 初始化默认键位映射（小键盘控制射击方向）
        keyMap = new HashMap<>();
        // 移动键（WASD）
        keyMap.put(Key.UP, KeyCode.W);
        keyMap.put(Key.DOWN, KeyCode.S);
        keyMap.put(Key.LEFT, KeyCode.A);
        keyMap.put(Key.RIGHT, KeyCode.D);
        // 射击方向键（小键盘）
        keyMap.put(Key.SHOOT_UP, KeyCode.UP);
        keyMap.put(Key.SHOOT_DOWN, KeyCode.DOWN);
        keyMap.put(Key.SHOOT_LEFT, KeyCode.LEFT);
        keyMap.put(Key.SHOOT_RIGHT, KeyCode.RIGHT);
        // 其他功能键
        keyMap.put(Key.NEXT_ROOM, KeyCode.E);
        keyMap.put(Key.PAUSE, KeyCode.ESCAPE);
        keyMap.put(Key.RESTART, KeyCode.R);
        keyMap.put(Key.MAP_TOGGLE, KeyCode.M); //控制小地图
        // 在构造函数中的按键映射部分添加：
        keyMap.put(Key.BACK_MENU, KeyCode.SPACE);
    }

    // 处理按键按下事件
    public void handleKeyPress(KeyEvent event) {
        KeyCode code = event.getCode();

        // 检查按下的键是否在我们的映射中
        for (Map.Entry<Key, KeyCode> entry : keyMap.entrySet()) {
            if (entry.getValue() == code) {
                keyStates.put(entry.getKey(), true);
                break;
            }
        }
    }

    // 处理按键释放事件
    public void handleKeyRelease(KeyEvent event) {
        KeyCode code = event.getCode();

        // 检查释放的键是否在我们的映射中
        for (Map.Entry<Key, KeyCode> entry : keyMap.entrySet()) {
            if (entry.getValue() == code) {
                keyStates.put(entry.getKey(), false);
                break;
            }
        }
    }

    // 检查按键是否按下
    public boolean isKeyPressed(Key key) {
        return keyStates.getOrDefault(key, false);
    }

    // 获取键位映射（用于配置界面）
    public Map<Key, KeyCode> getKeyMap() {
        return keyMap;
    }

    // 允许重新映射键位
    public void setKeyMapping(Key key, KeyCode code) {
        keyMap.put(key, code);
    }
}