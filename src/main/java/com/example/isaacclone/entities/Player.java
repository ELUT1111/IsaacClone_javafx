package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;

import java.util.Random;

public class Player extends Entity {
    private int health;
    private int maxHealth;
    private double damage;
    private double fireRate; // 射击频率（越低越快）
    private double fireCooldown; // 射击冷却时间
    private double tearRange; // 眼泪（子弹）射程
    private double tearSpeed; // 眼泪（子弹）速度

    private Image playerImage;
    private GameController controller;

    private boolean getArrow = false;
    private boolean getOuijaBoard = false;

    public Player(double x, double y) {
        super(x, y, 42, 50);
        this.maxHealth = 100;
        this.health = maxHealth;
        this.damage = 3.5;
        this.speed = 2.5;
        this.fireRate = 20; // 射击间隔（帧数）
        this.fireCooldown = 0;
        this.tearRange = 300; // 眼泪射程
        this.tearSpeed = 5; // 眼泪速度


        try {
            playerImage = new Image(getClass().getResourceAsStream("/images/character/Isaac.png"));
        }catch (Exception e){
            System.err.println("角色图片加载失败:"+e.getMessage());
            playerImage = null;
        }

    }
    
    /**
     * 设置GameController引用
     * @param controller GameController实例
     */
    public void setGameController(GameController controller) {
        this.controller = controller;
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

    public Random rand = new Random();
    private void handleShooting(InputHandler input, double delta) {
            if (fireCooldown > 0) {
                fireCooldown -= delta;
                return; // 冷却中，直接返回
            }

            double bulletStartX = x + width / 2;  // 子弹的起始X坐标 (玩家中心)
            double bulletStartY = y + height / 4; // 子弹的起始Y坐标 (玩家眼睛)
            double randAngle = rand.nextDouble() * 30.0 - 15.0; // 随机角度偏移
            boolean hasShot = false; // 标记是否已射击

            if (input.isKeyPressed(InputHandler.Key.SHOOT_RIGHT)) {
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
            } else if (input.isKeyPressed(InputHandler.Key.SHOOT_LEFT)) {
                randAngle += 180.0;
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
            } else if (input.isKeyPressed(InputHandler.Key.SHOOT_UP)) {
                randAngle += 270.0;
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
            } else if (input.isKeyPressed(InputHandler.Key.SHOOT_DOWN)) {
                randAngle += 90.0;
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
            }

            // 如果发生了射击，才重置冷却时间
            if (hasShot) {
                fireCooldown = fireRate;
                // 播放射击音效
                if (controller != null) {
                    controller.playShootSound();
                }
            }
    }

    private void constrainToRoom(Room room) {
        // 限制玩家在房间边界内
        x = Math.max(room.getLeftWall(), Math.min(x, room.getRightWall() - width));
        y = Math.max(room.getTopWall(), Math.min(y, room.getBottomWall() - height));
    }

    @Override
    public void render(GraphicsContext gc) {
        // 绘制玩家
        if(playerImage!=null){
            gc.drawImage(playerImage,x,y,width,height);
        }else {
            gc.setFill(Color.RED);
            gc.fillOval(x, y, width, height);
        }
    }

    // 受伤方法
    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
        if (health <= 0) {
            setAlive(false);
            System.out.println("GameOver, press R to restart");
            //TODO 添加素材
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

    public double getFireRate() {
        return fireRate;
    }

    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getMaxHealth() {
        return maxHealth;
    }
    public boolean isGetArrow() {
        return getArrow;
    }

    public void setGetArrow(boolean getArrow) {
        this.getArrow = getArrow;
    }

    public boolean isGetOuijaBoard() {
        return getOuijaBoard;
    }

    public void setGetOuijaBoard(boolean getOuijaBoard) {
        this.getOuijaBoard = getOuijaBoard;
    }
}