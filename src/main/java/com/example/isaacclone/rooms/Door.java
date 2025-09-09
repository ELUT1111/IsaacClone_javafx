package com.example.isaacclone.rooms;

import com.example.isaacclone.GameController;
import com.example.isaacclone.entities.Player;

import java.util.List;

public  class Door {
    private Room.DoorPosition position;
    private boolean isOpen;

    private double x = 0;
    private double y = 0;
    private int width;
    private int height;

    private List<Room> rooms;   //记录门两侧的房间 TODO

    public Door(Room.DoorPosition position) {
        this.position = position;
        this.isOpen = false; // 初始关闭，清理房间后打开
    }

    public boolean touchDoor(Player player)
    {
        if(!player.isAlive()||!isOpen()) return false;
        return x < player.getX() + player.getWidth() &&
                x + width > player.getX() &&
                y < player.getY() + player.getHeight() &&
                y + height > player.getY();
    }

    public void toggleRoom()
    {
        //TODO
        GameController.toggleRoom();
    }

    public Room.DoorPosition getPosition() { return position; }
    public boolean isOpen() { return isOpen; }
    public void open() { isOpen = true; }

    public void setPosition(Room.DoorPosition position) {
        this.position = position;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void addRooms(Room room) {
        this.rooms.add(room);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

}
