package com.example.isaacclone.entities;

import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import javafx.scene.canvas.GraphicsContext;

public class Obstacle extends Entity {
    public enum ObstacleType {
        STONE,
        SPINE
    }
    int damage;
    ObstacleType type;

    public Obstacle(double x, double y, double width, double height, ObstacleType type, int damage) {
        super(x, y, width, height);
        this.damage = damage;
        this.type = type;
    }

    @Override
    public void update(double delta, InputHandler input, Room room) {
        // 检查与玩家的碰撞
        checkPlayerCollision();
    }

    @Override
    public void render(GraphicsContext gc) {

    }
    private void checkPlayerCollision() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player != null && collidesWith(player) && player.isAlive()) {
            if(this.type == ObstacleType.SPINE) {

            }
        }
    }
}

