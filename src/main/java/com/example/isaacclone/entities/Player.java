package com.example.isaacclone.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;

public class Player extends Entity {
    private int health;
    private int maxHealth;
    private double damage;
    private double fireRate; // 射击频率（越低越快）
    private double fireCooldown; // 射击冷却时间
    private double tearRange; // 眼泪（子弹）射程
    private double tearSpeed; // 眼泪（子弹）速度

    public Player(double x, double y) {
        super(x, y, 30, 30);
        this.maxHealth = 3;
        this.health = maxHealth;
        this.damage = 3.5;
        this.speed = 2.5;
        this.fireRate = 20; // 射击间隔（帧数）
        this.fireCooldown = 0;
        this.tearRange = 300; // 眼泪射程
        this.tearSpeed = 5; // 眼泪速度
    }

    @Override
    public void update(double delta, InputHandler input, Room room) {
        // 处理移动
        handleMovement(input, delta);

        // 处理射击（多方向）
        handleShooting(input, delta);

        // 确保玩家在房间范围内
        constrainToRoom(room);

        // 更新冷却时间
        if (fireCooldown > 0) {
            fireCooldown -= delta;
        }
    }

    private void handleMovement(InputHandler input, double delta) {
        double moveX = 0;
        double moveY = 0;

        // 根据输入计算移动方向
        if (input.isKeyPressed(InputHandler.Key.UP)) {
            moveY -= speed * delta;
        }
        if (input.isKeyPressed(InputHandler.Key.DOWN)) {
            moveY += speed * delta;
        }
        if (input.isKeyPressed(InputHandler.Key.LEFT)) {
            moveX -= speed * delta;
        }
        if (input.isKeyPressed(InputHandler.Key.RIGHT)) {
            moveX += speed * delta;
        }

        // 归一化对角线移动速度
        if (moveX != 0 && moveY != 0) {
            double normalized = 1 / Math.sqrt(2);
            moveX *= normalized;
            moveY *= normalized;
        }

        // 应用移动
        x += moveX;
        y += moveY;
    }

    private void handleShooting(InputHandler input, double delta) {
        // 检查是否可以射击（冷却时间结束）
        if (fireCooldown > 0) {
            return;
        }

        // 计算射击方向（支持八方向）
        double dirX = 0;
        double dirY = 0;

        if (input.isKeyPressed(InputHandler.Key.SHOOT_UP)) {
            dirY = -1;
        }
        if (input.isKeyPressed(InputHandler.Key.SHOOT_DOWN)) {
            dirY = 1;
        }
        if (input.isKeyPressed(InputHandler.Key.SHOOT_LEFT)) {
            dirX = -1;
        }
        if (input.isKeyPressed(InputHandler.Key.SHOOT_RIGHT)) {
            dirX = 1;
        }

        // 如果有射击方向输入
        if (dirX != 0 || dirY != 0) {
            // 归一化对角线方向
            if (dirX != 0 && dirY != 0) {
                double normalized = 1 / Math.sqrt(2);
                dirX *= normalized;
                dirY *= normalized;
            }

            // 计算子弹初始位置（从玩家中心发出）
            double bulletX = x + width / 2 - 2; // 子弹宽度的一半偏移
            double bulletY = y + height / 2 - 2; // 子弹高度的一半偏移

            // 创建子弹（使用方向向量构造函数）
            Bullet bullet = new Bullet(
                    bulletX, bulletY,
                    10, 4,
                    damage, tearSpeed,
                    dirX, dirY
            );

            // 根据射程计算子弹最大生命周期（帧率60fps时的近似值）
            int maxLifetime = (int)(tearRange / (tearSpeed * (60/1000.0)));
            bullet.setMaxLifetime(maxLifetime);

            EntityManager.getInstance().addEntity(bullet);

            // 重置冷却时间
            fireCooldown = fireRate;
        }
    }

    private void constrainToRoom(Room room) {
        // 限制玩家在房间边界内
        x = Math.max(room.getLeftWall(), Math.min(x, room.getRightWall() - width));
        y = Math.max(room.getTopWall(), Math.min(y, room.getBottomWall() - height));
    }

    @Override
    public void render(GraphicsContext gc) {
        // 绘制玩家（红色圆形）
        gc.setFill(Color.RED);
        gc.fillOval(x, y, width, height);
    }

    // 受伤方法
    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
        if (health <= 0) {
            setAlive(false);
            System.out.println("GameOver");
        }
    }

    // 恢复生命值
    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    // getter和setter方法
    public int getHealth() { return health; }
    public double getDamage() { return damage; }
    public double getSpeed() { return speed; }

    public void setDamage(double damage) { this.damage = damage; }
    public void setSpeed(double speed) { this.speed = speed; }
    public void setFireRate(double fireRate) { this.fireRate = fireRate; }
    public void setTearRange(double tearRange) { this.tearRange = tearRange; }
    public void setTearSpeed(double tearSpeed) { this.tearSpeed = tearSpeed; }
}