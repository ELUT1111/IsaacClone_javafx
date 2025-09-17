package com.example.isaacclone.entities;

import com.example.isaacclone.animation.AnimationData;
import com.example.isaacclone.animation.AnimationRenderer;
import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import javafx.animation.Animation;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;

public class Enemy extends Entity {
    public double damage;
    int health;
    public EnemyType type;
    private Random random;
    private double moveTimer;
    private double moveInterval;
    private double targetX;
    private double targetY;

    Image enemyImage;

    private long lastDamageTime = 0;
    private static final long DAMAGE_COOLDOWN = 1000; // 1秒伤害冷却

    private long lastShotTime = 0; // 上次射击时间
    private double shotInterval; // 射击间隔

    private List<Image> animationFrames; // 动画帧列表
    private AnimationData animationData; // 动画控制器
    private double prevX, prevY; // 上一帧位置，用于判断是否移动
    private boolean isMoving = false; // 是否正在移动
    private GameController gameController; // 用于获取动画容器
    private Image idleImage; // 静止时的图片
    private int aniInterval; //动画帧切换间隔

    //SPDIER_MOTHER属性
    private static long BORN_INTERVAL = 7000 - GameController.currentFloor * 500; // 每楼层减少500ms
    private long lastBornTime; // 上次生成敌人的时间
    private final int minBornInterval = 2000; // 最小生成间隔

    // 敌人类型枚举
    public enum EnemyType {
        NORMAL(16 +GameController.currentFloor*4, 1, 1.0),
        FAST(7 + GameController.currentFloor*3, 1, 1.8),
        STRONG(20 + GameController.currentFloor*4, 2, 0.7),
        DRAGONFLY(25 + GameController.currentFloor*5, 1, 0.5),
        HOSTHEAD(10 + GameController.currentFloor*3, 1 , 0),
        SPIDER_MOTHER(20 + GameController.currentFloor*4, 1, 0),
        BOSS( 60 + GameController.currentFloor*30, 2, 1.2);

        public final int health;
        public final double damage;
        public final double speed;

        EnemyType(int health, double damage, double speed) {
            this.health = health;
            this.damage = damage;
            this.speed = speed;
        }
    }



    public Enemy(double x, double y, EnemyType type) {
        super(x, y, 48, 48);
        this.type = type;
        this.health = type.health;
        this.damage = type.damage;
        this.speed = type.speed;
        this.random = new Random();
        this.moveTimer = 0;
        this.moveInterval = 100; // 敌人改变移动方向的时间间隔
        if(GameController.player!=null){
            this.gameController = GameController.player.getController();
        }
        this.prevX = x;
        this.prevY = y;
        this.aniInterval = AnimationRenderer.defaultInterval;

        loadImageForType();
        loadAnimationFramesForType();

        if (type == EnemyType.HOSTHEAD) {
            this.shotInterval = 2000; //每2秒射一次
        } else if (type == EnemyType.DRAGONFLY) {
            this.aniInterval = 250;
            this.shotInterval = 4000;
        } else if(type == EnemyType.NORMAL){
            this.aniInterval = 50;
        }
        else {
            this.shotInterval = 0; //其他敌人不射击
        }

    }

    private void loadImageForType(){
        String imageName = "";
        switch (type){
            case NORMAL:
                imageName = "monster/fly_hush/0.png";
                //imageName = "monster/monster_redfly0_front.png";
                this.width = 25;
                this.height = 25;
                aniInterval = 10000;
                break;
            case FAST:
                //imageName = "monster/spider.png";
                imageName = "monster/spider/0.png";
                this.width = 25;
                this.height = 25;
                aniInterval = 150;
                break;
            case STRONG:
                imageName = "monster/people_head_back.png";
                break;
            case DRAGONFLY:
                imageName = "monster/dragonfly/0.png";
                aniInterval = 250;
                break;
            case HOSTHEAD:
                imageName = "monster/hosthead/1.png";
                this.width = 48;
                this.height = 60;
                break;
            case SPIDER_MOTHER:
                imageName = "monster/spider_mother/0.png";
                break;
            case BOSS:
                if((EntityManager.randBoss + GameController.currentFloor) %3 ==0){
                imageName = "monster/boss_steven/steven_0.png";
                } else if ((EntityManager.randBoss + GameController.currentFloor) %3 ==1) {
                    imageName = "monster/boss_chad/chad_0.png";
                }else{
                    imageName = "monster/boss_ultragreed/ultragreed_0.png";
                }
                break;
        }

        this.enemyImage = ResLoader.getInstance().loadImage(imageName);
    }



    @Override
    public void update(double delta, InputHandler input, Room room) {
        //记录上一帧位置
        prevX = x;
        prevY = y;

        //执行移动逻辑
        moveTowardsPlayer(delta, room);
        checkPlayerCollision();
        constrainToRoom(room);

        checkShoot();

        //处理特殊逻辑敌人
        if(type == EnemyType.SPIDER_MOTHER){
            born();
        }
        if(type ==EnemyType.DRAGONFLY || type == EnemyType.NORMAL || type ==EnemyType.FAST){
        //判断是否移动
        double moveThreshold = 0; // 移动判断位移差临界点
        isMoving = Math.abs(x - prevX) > moveThreshold|| Math.abs(y - prevY) > moveThreshold;

        //为有动画的敌人控制动画播放
        controlAnimation();
        }
        syncAnimationPosition();
    }

    //动画相关函数待完善
    private void loadAnimationFramesForType() {
        animationFrames = new ArrayList<>();
        switch (type) {
            case FAST:
                animationFrames.add(ResLoader.getInstance().loadImage("monster/spider/0.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/spider/1.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/spider/2.png"));
                idleImage = ResLoader.getInstance().loadImage("monster/spider/0.png");
                break;
            case NORMAL:
                animationFrames.add(ResLoader.getInstance().loadImage("monster/fly_hush/0.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/fly_hush/0.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/fly_hush/0.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/fly_hush/2.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/fly_hush/2.png"));
                idleImage = ResLoader.getInstance().loadImage("monster/fly_hush/0.png");
                break;
            case DRAGONFLY:
                animationFrames.add(ResLoader.getInstance().loadImage("monster/dragonfly/0.png"));
                animationFrames.add(ResLoader.getInstance().loadImage("monster/dragonfly/1.png"));
                idleImage = ResLoader.getInstance().loadImage("monster/dragonfly/0.png");
                break;
            default:
                // 默认为单张图片
                idleImage = enemyImage;
                break;
        }
    }

    // 控制动画播放/暂停
    private void controlAnimation() {
        // 若没有动画帧，直接返回
        if (animationFrames==null||animationFrames.isEmpty()) {return;}

        // 初始化动画
        if (animationData == null) {
            // 使用AnimationRenderer创建动画，传入游戏主容器
            animationData = AnimationRenderer.renderAnimation(
                    gameController.getGamePane(),
                    animationFrames,
                    x , y ,
                    width, height,aniInterval
            );
            // 初始显示静止帧
            animationData.imageView.setImage(idleImage);
        }
        // 根据移动状态控制动画
        Timeline timeline = animationData.timeline;
        if (isMoving) {
            // 移动时播放动画
            if (timeline.getStatus() != Animation.Status.RUNNING) {
                timeline.play();
            }
        }
        syncAnimationPosition();
    }
    private void syncAnimationPosition() {
        //同步动画位置
        if (animationData != null && animationData.imageView != null) {
            Platform.runLater(() -> {
                animationData.imageView.setLayoutX(x);
                animationData.imageView.setLayoutY(y);
            });
        }
    }

    public void moveTowardsPlayer(double delta, Room room) {
        // 获取玩家引用
        Player player = EntityManager.getInstance().getPlayer();

        if (player != null && player.isAlive()) {
            // 计算向玩家移动的方向
            double dx = player.getX() - x;
            double dy = player.getY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            // 如果离玩家足够远，则向玩家移动
            if (distance > 50) {
                dx /= distance;
                dy /= distance;

                x += dx * speed * delta;
                y += dy * speed * delta;
            } else {
                // 近距离时随机移动
                moveRandomly(delta, room);
            }
        } else {
            // 如果没有玩家，随机移动
            moveRandomly(delta, room);
        }
    }

    private void moveRandomly(double delta, Room room) {
        moveTimer += delta;

        // 定期改变移动目标位置
        if (moveTimer >= moveInterval) {
            moveTimer = 0;
            // 在房间内随机选择一个目标位置
            targetX = room.getLeftWall() + random.nextDouble() * (room.getRightWall() - width - room.getLeftWall());
            targetY = room.getTopWall() + random.nextDouble() * (room.getBottomWall() - height - room.getTopWall());
        }

        // 向目标位置移动
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 5) {
            dx /= distance;
            dy /= distance;

            x += dx * speed * delta;
            y += dy * speed * delta;
        }
    }

    public void checkPlayerCollision() {
        Player player = EntityManager.getInstance().getPlayer();
        long currentTime = System.currentTimeMillis();

        if (player != null && player.collidesWithHitbox(this) && player.isAlive()
                && currentTime - lastDamageTime > DAMAGE_COOLDOWN) {
            // 敌人接触到玩家，造成伤害
            player.takeDamage((int)damage);
            lastDamageTime = currentTime; // 记录上次伤害时间
        }
    }

    public void constrainToRoom(Room room) {
        x = Math.max(room.getLeftWall(), Math.min(x, room.getRightWall() - width));
        y = Math.max(room.getTopWall(), Math.min(y, room.getBottomWall() - height));
    }

    @Override
    public void render(GraphicsContext gc) {
        if(animationFrames == null ||animationFrames.isEmpty()){
            gc.drawImage(enemyImage,x,y,width,height);
        }
        //gc.drawImage(enemyImage,x,y,width,height);
        // 绘制生命值条
        gc.setFill(Color.RED);
        double healthBarWidth = (health / (double)type.health) * width;
        gc.fillRect(x, y - 5, healthBarWidth, 3);
    }

    // 受伤方法
    public void takeDamage(double damage) {
        health -= damage;
        syncAnimationPosition();
        if (health <= 0) {
            setAlive(false);
            // 停止并清理动画
            cleanupAnimation();
        }
    }
    public void checkShoot(){
        if (type == EnemyType.HOSTHEAD || type == EnemyType.DRAGONFLY) {
            long currentTime = System.currentTimeMillis();
            // 检查是否达到射击间隔
            if (currentTime - lastShotTime >= shotInterval) {
                shootAtPlayer(); // 发射子弹
                lastShotTime = currentTime; // 更新上次射击时间
            }
        }
    }
    private void shootAtPlayer() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player == null || !player.isAlive()) {
            return; // 玩家不存在或死亡时不发射
        }

        // 计算朝向玩家的方向向量
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0) {
            return; // 避免除以0
        }

        // 归一化方向向量
        double dirX = dx / distance;
        double dirY = dy / distance;

        // 创建非追踪的红色子弹
        EnemyBullet bullet = null;
        if(type == EnemyType.HOSTHEAD){
            bullet = new EnemyBullet(
                    x + width/2 - 5, // 子弹从敌人中心发出
                    y + height/2 - 5,
                    10, 10,
                    damage, // 子弹伤害
                    2.0, // 子弹速度
                    dirX, dirY, // 朝向玩家的方向
                    false, // 不追踪
                    this // 发射者为当前敌人
            );
        }else if(type == EnemyType.DRAGONFLY){
            bullet = new EnemyBullet(
                    x + width/2 - 5, // 子弹从敌人中心发出
                    y + height/2 - 5,
                    25, 25,
                    damage, // 子弹伤害
                    1.5, // 子弹速度
                    dirX, dirY, // 朝向玩家的方向
                    true,
                    this // 发射者为当前敌人
            );
            bullet.setMaxLifetime(400);
            bullet.setHomingFactor(0.03);
        }
        
        // 将子弹添加到实体管理器
        EntityManager.getInstance().addEntity(bullet);
    }

    // 在自身中心生成FAST敌人
    private void bornFastEnemy() {
        // 计算生成位置
        double centerX = this.x + this.width / 2 - 24;
        double centerY = this.y + this.height / 2 - 24;

        // 创建FAST敌人并添加到实体管理器
        Enemy fastEnemy = new Enemy(centerX, centerY, EnemyType.FAST);
        EntityManager.getInstance().addEntity(fastEnemy);
    }
    public void born() {
        // 定时生成FAST敌人
        if(this.type == EnemyType.SPIDER_MOTHER){
            long currentTime = System.currentTimeMillis();
            long actualInterval = Math.max(BORN_INTERVAL, minBornInterval); // 确保间隔不小于最小值

            if (currentTime - lastBornTime >= actualInterval) {
                bornFastEnemy();
                lastBornTime = currentTime; // 重置计时器
            }
        }
    }

    public EnemyType getType() {
        return type;
    }
    // 清理动画
    public void cleanupAnimation() {
        if (animationData != null) {
            if(animationData.timeline != null){
                animationData.timeline.stop();
            }
            //从父容器中移除ImageView
            Platform.runLater(() -> {
                if (animationData == null || animationData.imageView == null) {
                    return;
                }
                Pane parent = (Pane) animationData.imageView.getParent();
                if (parent != null) {
                    parent.getChildren().remove(animationData.imageView); // 原报错行
                }

                // 清空引用
                animationData.timeline = null;
                animationData.imageView = null;
            });
        }
    }
}

