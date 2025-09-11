package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;

public class Bullet extends Entity {
    private double damage;
    private double directionX;
    private double directionY;
    private int lifetime; // 子弹生命周期（帧数）
    private int maxLifetime; // 最大生命周期

    private Image bulletImage = ResLoader.getInstance().loadImage("bullet/bullet0_back.jpg"); //提前缓存子弹图片
    private GameController gameController;

    public Bullet(double x, double y, double width, double height,
                  double damage, double speed, double angle) {
        super(x, y, width, height);
        this.damage = damage;
        this.speed = speed;

        // 根据角度计算方向向量
        this.directionX = Math.cos(Math.toRadians(angle));
        this.directionY = Math.sin(Math.toRadians(angle));

        this.maxLifetime = 120; // 子弹存在的最大帧数
        this.lifetime = maxLifetime;

//        try {
//            bulletImage = new Image(getClass().getResourceAsStream("/images/bullet/bullet0_back.jpg"));
//        }catch (Exception e){
//            System.err.println("角色图片加载失败:"+e.getMessage());
//            bulletImage = null;
//        }

    }

    // 重载构造函数，直接指定方向
    public Bullet(double x, double y, double width, double height,
                  double damage, double speed, double dirX, double dirY) {
        super(x, y, width, height);
        this.damage = damage;
        this.speed = speed;
        this.directionX = dirX;
        this.directionY = dirY;
        this.maxLifetime = 120;
        this.lifetime = maxLifetime;
    }

    // 重载构造函数，添加GameController参数
    public Bullet(double x, double y, double width, double height,
                  double damage, double speed, double angle, GameController controller) {
        super(x, y, width, height);
        this.damage = damage;
        this.speed = speed;
        this.gameController = controller;

        // 根据角度计算方向向量
        this.directionX = Math.cos(Math.toRadians(angle));
        this.directionY = Math.sin(Math.toRadians(angle));

        this.maxLifetime = 120; // 子弹存在的最大帧数
        this.lifetime = maxLifetime;

//        try {
//            bulletImage = new Image(getClass().getResourceAsStream("/images/bullet/bullet0_back.jpg"));
//        }catch (Exception e){
//            System.err.println("角色图片加载失败:"+e.getMessage());
//            bulletImage = null;
//        }
    }

    // 重载构造函数，直接指定方向和GameController
    public Bullet(double x, double y, double width, double height,
                  double damage, double speed, double dirX, double dirY, GameController controller) {
        super(x, y, width, height);
        this.damage = damage;
        this.speed = speed;
        this.directionX = dirX;
        this.directionY = dirY;
        this.gameController = controller;
        this.maxLifetime = 120;
        this.lifetime = maxLifetime;
    }

    //Bullet类
    public void setMaxLifetime(int maxLifetime) {
        this.maxLifetime = maxLifetime;
        this.lifetime = maxLifetime; // 重置当前生命周期
    }

    @Override
    public void update(double delta, InputHandler input, Room room) {

        // 移动子弹
        x += directionX * speed * delta;
        y += directionY * speed * delta;

        // 减少生命周期
        lifetime -= delta;
        if (lifetime <= 0) {
            setAlive(false);
            return;
        }

        // 检查是否击中敌人
        checkEnemyCollision();

        // 检查是否超出房间边界
        if (x < room.getLeftWall() || x + width > room.getRightWall() ||
                y < room.getTopWall() || y + height > room.getBottomWall()) {
            setAlive(false);

//            System.out.println("子弹超出边界销毁：x=" + x + ", y=" + y +
//                    "，边界：(" + room.getLeftWall() + "," + room.getTopWall() +
//                    ")-(" + room.getRightWall() + "," + room.getBottomWall() + ")");
        }

    }

    private void checkEnemyCollision() {
        // 检查与敌人的碰撞
        for (Enemy enemy : EntityManager.getInstance().getEnemies()) {
            if (enemy.isAlive() && collidesWith(enemy)) {
                enemy.takeDamage(damage);
                if(EntityManager.getInstance().getPlayer().isAlive() && !EntityManager.getInstance().getPlayer().isGetArrow()){
                    setAlive(false); // 击中敌人后子弹消失
                }
                // 播放敌人受伤音效
                if (gameController != null) {
                    gameController.shootBreakSound();
                }
                break;
            }
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        // 绘制子弹（黄色矩形）
        if(!alive)return;

        if(bulletImage!=null){
            gc.drawImage(bulletImage,x,y,width,height);
        }else{
            gc.setFill(Color.YELLOW);
            gc.fillRect(x, y, width, height);
        }
    }
}