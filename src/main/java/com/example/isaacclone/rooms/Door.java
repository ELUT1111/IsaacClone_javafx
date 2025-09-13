package com.example.isaacclone.rooms;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import com.example.isaacclone.entities.Player;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public  class Door {
    private Direction position;
    private boolean isOpen;

    private double x = 0;
    private double y = 0;
    private int width;
    private int height;

    private  int type = 0; // 1,2,3,4,5 normal treasure shop boss secret
    private Image openImage;
    private Image closeImage;

    public Map<Direction, Room> connectedRooms;   //记录门两侧的房间

    public Door(Direction position) {
        this.position = position;
        this.isOpen = false; // 初始关闭，清理房间后打开
        connectedRooms = new HashMap<Direction, Room>();
        this.openImage = ResLoader.getInstance().loadImage("ui/doors/normaldoor_open.png");
        this.closeImage = ResLoader.getInstance().loadImage("ui/doors/normaldoor_close.png");
    }

    public boolean touchDoor(Player player)
    {
        if(!player.isAlive()||!isOpen()) return false;
        return x < player.getX() + player.getWidth() &&
                x + width > player.getX() &&
                y < player.getY() + player.getHeight() &&
                y + height > player.getY();
    }

    public void setUpImage(Room currentRoom,Room nextRoom){
        if(currentRoom==null||nextRoom==null) return;

        if(currentRoom.getType() == Room.RoomType.BOSS || nextRoom.getType() == Room.RoomType.BOSS){
            setOpenImage(ResLoader.getInstance().loadImage("ui/doors/bossdoor_open.png"));
            setCloseImage(ResLoader.getInstance().loadImage("ui/doors/bossdoor_close.png"));
            type = 4;
        }else if(nextRoom.getType() == Room.RoomType.SHOP){
            setOpenImage(ResLoader.getInstance().loadImage("ui/doors/shopdoor_open.png"));
            setCloseImage(ResLoader.getInstance().loadImage("ui/doors/shopdoor_close.png"));
            type = 3;
        }else if(nextRoom.getType() == Room.RoomType.TREASURE){
            setOpenImage(ResLoader.getInstance().loadImage("ui/doors/treasuredoor_open.png"));
            setCloseImage(ResLoader.getInstance().loadImage("ui/doors/treasuredoor_close.png"));
            type = 2;
        }else if(nextRoom.getType() == Room.RoomType.SECRET){
            setOpenImage(ResLoader.getInstance().loadImage("ui/doors/secretdoor_open.png"));
            setCloseImage(ResLoader.getInstance().loadImage("ui/doors/secretdoor_close.png"));
            type = 5;
        }
        else{
            setOpenImage(ResLoader.getInstance().loadImage("ui/doors/normaldoor_open.png"));
            setCloseImage(ResLoader.getInstance().loadImage("ui/doors/normaldoor_close.png"));
            type = 1;
        }
    }

    public Direction getPosition() { return position; }
    public boolean isOpen() { return isOpen; }
    public void open() { isOpen = true; }

    public void setPosition(Direction position) {
        this.position = position;
    }

    public void setOpen(boolean open) {
        isOpen = open;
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

    public Image getOpenImage() {
        return openImage;
    }

    public void setOpenImage(Image openImage) {
        this.openImage = openImage;
    }

    public Image getCloseImage() {
        return closeImage;
    }

    public void setCloseImage(Image closeImage) {
        this.closeImage = closeImage;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
