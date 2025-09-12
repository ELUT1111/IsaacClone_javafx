package com.example.isaacclone.rooms;

import java.util.Random;

public class RoomGenerator {
    public static int currentRoomNumber = 1;
    private static Random random = new Random();

    // 生成随机房间
    public static Room generateRandomRoom() {

        // 房间内可行走边界：为匹配背景墙体，留出统一内边距
        int canvasWidth = 800;
        int canvasHeight = 600;
        int marginX = 80;  // 左右内边距
        int marginY = 80;  // 上下内边距

        int leftWall = marginX;
        int rightWall = canvasWidth - marginX;
        int topWall = marginY;
        int bottomWall = canvasHeight - marginY;


        // 随机选择房间类型
        Room.RoomType type = getRandomRoomType();

        // 创建并返回新房间
        Room newRoom = new Room(currentRoomNumber++, type, leftWall, rightWall, topWall, bottomWall);
        System.out.println("生成房间: "+type);
        return newRoom;
    }

    // 随机选择房间类型
    private static Room.RoomType getRandomRoomType() {
        int rand = random.nextInt(100);

        // 概率分布：普通房间70%，宝藏房间10%，BOSS房间5%，商店5%，秘密房间10%
        if (rand < 70) {
            return Room.RoomType.NORMAL;
        } else if (rand < 80) {
            return Room.RoomType.TREASURE;
        } else if (rand < 85) {
            return Room.RoomType.BOSS;
        } else if (rand < 90) {
            return Room.RoomType.SHOP;
        } else {
            return Room.RoomType.SECRET;
        }
    }

    // 重置房间编号
    public static void resetRoomNumbering() {
        currentRoomNumber = 1;
    }
}
