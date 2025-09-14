package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class EnemyBullet extends Bullet {
    // 敌人子弹的特殊属性
    private boolean isHoming = false; // 是否追踪玩家
    private double homingFactor = 0.02; // 追踪强度

    public EnemyBullet(double x, double y, double width, double height,
                       double damage, double speed, double dirX, double dirY, Enemy shooter) {
        super(x, y, width, height, damage, speed, dirX, dirY);
        setMaxLifetime(180);
        this.shooter = shooter;
    }

    public EnemyBullet(double x, double y, double width, double height,
                       double damage, double speed, double dirX, double dirY, boolean isHoming, Enemy shooter) {
        super(x, y, width, height, damage, speed, dirX, dirY);
        this.isHoming = isHoming;
        setMaxLifetime(240);
        this.shooter = shooter;
    }

    @Override
    public void update(double delta, InputHandler input, Room room) {
        // 如果是追踪子弹，更新方向朝向玩家
        if (isHoming) {
            Player player = EntityManager.getInstance().getPlayer();
            if (player != null && player.isAlive()) {
                double dx = player.getX() - x;
                double dy = player.getY() - y;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance > 0) {
                    directionX += (dx / distance) * homingFactor;
                    directionY += (dy / distance) * homingFactor;

                    // 保持速度不变
                    double dirLength = Math.sqrt(directionX * directionX + directionY * directionY);
                    if (dirLength > 0) {
                        directionX /= dirLength;
                        directionY /= dirLength;
                    }
                }
            }
        }
        // 移动子弹
        x += directionX * speed * delta;
        y += directionY * speed * delta;

        // 减少生命周期
        lifetime -= delta;
        if (lifetime <= 0) {
            setAlive(false);
            return;
        }
        // 检查是否击中玩家
        checkPlayCollision();

        // 检查是否超出房间边界
        if (x < room.getLeftWall() || x + width > room.getRightWall() ||
                y < room.getTopWall() || y + height > room.getBottomWall()) {
            setAlive(false);
        }
    }

    private void checkPlayCollision() {
        // 检查与玩家的碰撞
        Player player = EntityManager.getInstance().getPlayer();
        if(player != null && player.isAlive()) {
            if(player.collidesWithHitbox(this)){
                player.takeDamage(1);
                setAlive(false);
            }
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!alive) return;

        // 敌人子弹
        //TODO
        gc.setFill(Color.RED);
        gc.fillOval(x, y, width, height);
    }

    public double getHomingFactor() {
        return homingFactor;
    }

    public void setHomingFactor(double homingFactor) {
        this.homingFactor = homingFactor;
    }
}