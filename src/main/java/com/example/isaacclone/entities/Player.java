package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import com.example.isaacclone.rooms.Direction;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;

import java.util.HashMap;
import java.util.Map;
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
    private boolean getTranscendence = false;

    // 用一个内部类来储存身体部件
    private static class AnimationSet{
        Image[] headFrames;
        Image[] lowerBodyFrames;
    }

    // 动画相关属性

    private Map<Direction,AnimationSet> animations;      // 存储各个方向动画帧
    private Direction movingDirection;// 玩家当前的朝向
    private Direction facingDirection;// 头的朝向
    private PlayerAnimationState currentState;          // 玩家当前的动画状态

    private double animationTimer;    //帧计时器
    private int currentFrameIndex;   //当前动画帧索引
    private final double FRAME_DURATION = 0.15;



    public Player(double x, double y) {
        super(x, y, 64, 64);
        this.maxHealth = 100;
        this.health = maxHealth;
        this.damage = 3.5;
        this.speed = 2.5;
        this.fireRate = 40; // 射击间隔（帧数）
        this.fireCooldown = 0;
        this.tearRange = 300; // 眼泪射程
        this.tearSpeed = 3; // 眼泪速度

        // 初始化动画状态
        this.movingDirection = Direction.DOWN;
        this.facingDirection = Direction.DOWN;
        this.currentState = PlayerAnimationState.IDLE;

        this.animations = new HashMap<>();
        loadAnimationFrames();    //加载动画
    }

    public enum Direction{
        UP,DOWN,LEFT,RIGHT,IDLE  //idle是静止状态
    }

    public enum PlayerAnimationState{
        IDLE,WALK
    }

    // 加载动画帧的方法
    private void loadAnimationFrames() {
        ResLoader resLoader = ResLoader.getInstance();


        try {
            // --- 预先加载共用的动画帧 ---
            Image[] downBodyFrames = {
                    resLoader.loadImage("character/isaac_walk1_back.png"),
                    resLoader.loadImage("character/isaac_walk2_back.png"),
                    resLoader.loadImage("character/isaac_walk3_back.png"),
                    resLoader.loadImage("character/isaac_walk4_back.png"),
                    resLoader.loadImage("character/isaac_walk5_back.png"),
                    resLoader.loadImage("character/isaac_walk6_back.png"),
                    resLoader.loadImage("character/isaac_walk7_back.png"),
                    resLoader.loadImage("character/isaac_walk8_back.png"),
                    resLoader.loadImage("character/isaac_walk9_back.png"),
            };

            // --- 加载待机动画 ---
            AnimationSet idleSet = new AnimationSet();
            idleSet.headFrames = new Image[]{ resLoader.loadImage("character/isaac0_back.png") }; // 假设待机头是向下的头
            idleSet.lowerBodyFrames = new Image[]{ resLoader.loadImage("character/isaac_walk0_back.png") };
            animations.put(Direction.IDLE, idleSet);

            // --- 加载向下的动画 ---
            AnimationSet downSet = new AnimationSet();
            downSet.headFrames = new Image[]{ resLoader.loadImage("character/isaac0_back.png") };
            downSet.lowerBodyFrames = downBodyFrames;
            animations.put(Direction.DOWN, downSet);

            // --- 加载向上的动画 ---
            AnimationSet upSet = new AnimationSet();
            upSet.headFrames = new Image[]{ resLoader.loadImage("character/isaac2_back.png") };
            upSet.lowerBodyFrames = downBodyFrames;
            animations.put(Direction.UP, upSet);

            // --- 加载向左的动画 ---
            AnimationSet leftSet = new AnimationSet();
            leftSet.headFrames = new Image[]{ resLoader.loadImage("character/isaac3_back.png") };
            leftSet.lowerBodyFrames = new Image[]{
                    resLoader.loadImage("character/isaac_walk1_left_back.png"),
                    resLoader.loadImage("character/isaac_walk2_left_back.png"),
                    resLoader.loadImage("character/isaac_walk3_left_back.png"),
                    resLoader.loadImage("character/isaac_walk4_left_back.png"),
                    resLoader.loadImage("character/isaac_walk5_left_back.png"),
                    resLoader.loadImage("character/isaac_walk6_left_back.png"),
                    resLoader.loadImage("character/isaac_walk7_left_back.png"),
                    resLoader.loadImage("character/isaac_walk8_left_back.png"),
                    resLoader.loadImage("character/isaac_walk9_left_back.png"),
            };
            animations.put(Direction.LEFT, leftSet);

            // --- 加载向右的动画 ---
            AnimationSet rightSet = new AnimationSet();
            rightSet.headFrames = new Image[]{ resLoader.loadImage("character/isaac1_back.png") };
            rightSet.lowerBodyFrames = new Image[]{
                    resLoader.loadImage("character/isaac_walk1_side_back.png"),
                    resLoader.loadImage("character/isaac_walk2_side_back.png"),
                    resLoader.loadImage("character/isaac_walk3_side_back.png"),
                    resLoader.loadImage("character/isaac_walk4_side_back.png"),
                    resLoader.loadImage("character/isaac_walk5_side_back.png"),
                    resLoader.loadImage("character/isaac_walk6_side_back.png"),
                    resLoader.loadImage("character/isaac_walk7_side_back.png"),
                    resLoader.loadImage("character/isaac_walk8_side_back.png"),
                    resLoader.loadImage("character/isaac_walk9_side_back.png"),
            };
            animations.put(Direction.RIGHT, rightSet);

        } catch (Exception e) {
            System.err.println("加载玩家分层动画失败: " + e.getMessage());
            e.printStackTrace();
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
        if(!isAlive())return;

        double prevX = x;
        double prevY = y;

        // 核心更新顺序
        handleFacingDirection(input);   // 1. 根据射击键决定头的朝向
        handleMovement(input, delta);     // 2. 根据移动键更新坐标
        constrainToRoom(room);            // 3. 限制在房间内
        updateAnimationState(delta, prevX, prevY); // 4. 根据坐标变化更新动画状态
        handleShooting(input, delta);     // 5. 处理射击逻辑

        // 更新射击冷却
        if (fireCooldown > 0) {
            fireCooldown -= delta;
        }
    }

    /**
     * 根据射击按键，决定头的朝向
     */
    private void handleFacingDirection(InputHandler input) {
        if (input.isKeyPressed(InputHandler.Key.SHOOT_UP)) {
            facingDirection = Direction.UP;
        } else if (input.isKeyPressed(InputHandler.Key.SHOOT_DOWN)) {
            facingDirection = Direction.DOWN;
        } else if (input.isKeyPressed(InputHandler.Key.SHOOT_LEFT)) {
            facingDirection = Direction.LEFT;
        } else if (input.isKeyPressed(InputHandler.Key.SHOOT_RIGHT)) {
            facingDirection = Direction.RIGHT;
        }
        // 如果没有按射击键，头的方向就跟随身体的移动方向
        else {
            // 如果身体在动，头就跟身体一个方向
            if (currentState == PlayerAnimationState.WALK) {
                facingDirection = movingDirection;
            }
            // 如果身体不动，头保持上一个方向
        }
    }

    /**
     * 更新动画状态和帧索引
     */
    private void updateAnimationState(double delta, double prevX, double prevY) {
        boolean isMoving = (x != prevX || y != prevY);

        if (isMoving) {
            currentState = PlayerAnimationState.WALK;
            // 更新身体的移动方向
            double dx = x - prevX;
            double dy = y - prevY;
            if (Math.abs(dx) > Math.abs(dy)) { // 水平移动更显著
                movingDirection = (dx > 0) ? Direction.RIGHT : Direction.LEFT;
            } else { // 垂直移动更显著
                movingDirection = (dy > 0) ? Direction.DOWN : Direction.UP;
            }

            // 更新动画计时器，用于切换帧
            animationTimer += delta;
            if (animationTimer >= FRAME_DURATION) {
                animationTimer -= FRAME_DURATION;

                // 先把动画集取出来，存到一个变量里
                AnimationSet currentAnim = animations.get(movingDirection);

                if (currentAnim != null && currentAnim.lowerBodyFrames != null) {
                    int frameCount = currentAnim.lowerBodyFrames.length;
                    if (frameCount > 0) {
                        currentFrameIndex = (currentFrameIndex + 1) % frameCount;
                    }
                }
            }
        } else {
            currentState = PlayerAnimationState.IDLE;
            currentFrameIndex = 0; // 静止时，重置到第一帧
        }
    }

    public GameController getGameController() {
        return controller;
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
        //TODO: 在getTranscendence状态下，只绘制头部
        if (!isAlive()) return;

        Image lowerBodyFrame = null;
        Image headFrame = null;

        // 获取当前朝向的头部图片
        AnimationSet faceAnim = animations.get(facingDirection);
        if (faceAnim != null && faceAnim.headFrames != null && faceAnim.headFrames.length > 0) {
            headFrame = faceAnim.headFrames[0];
        } else {
            System.err.println("头部动画未加载，facingDirection: " + facingDirection);
        }

        // 获取身体动画（由 movingDirection 决定）
        AnimationSet bodyAnim = animations.get(movingDirection);
        if (bodyAnim != null && bodyAnim.lowerBodyFrames != null && bodyAnim.lowerBodyFrames.length > 0) {
            if (currentState == PlayerAnimationState.WALK) {
                if (currentFrameIndex < bodyAnim.lowerBodyFrames.length) {
                    lowerBodyFrame = bodyAnim.lowerBodyFrames[currentFrameIndex];
                } else {
                    System.err.println("身体动画帧索引越界，currentFrameIndex: " + currentFrameIndex + ", 最大长度: " + bodyAnim.lowerBodyFrames.length);
                    lowerBodyFrame = bodyAnim.lowerBodyFrames[0]; // 回退到第一帧
                }
            } else {
                lowerBodyFrame = bodyAnim.lowerBodyFrames[0]; // 静止时使用第一帧
            }
        } else {
            System.err.println("身体动画未加载，movingDirection: " + movingDirection);
        }


        if (headFrame != null) {
            // 将 96x96 的头部图片，缩小并绘制到 64x32 的区域
            gc.drawImage(headFrame, x, y, 64,64);
        } else {
            gc.setFill(Color.PINK);
            gc.fillOval(x, y, 64,64);
        }

// 1. 先绘制下半身
        if (lowerBodyFrame != null) {
            // 将 96x96 的身体图片，缩小并绘制到 64x32 的区域
            gc.drawImage(lowerBodyFrame, x, y+20, 64, 64);
        } else {
            gc.setFill(Color.BLUE);
            gc.fillRect(x, y,64, 64);
        }

// 2. 再绘制头部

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

    public boolean isGetTranscendence() {
        return getTranscendence;
    }

    public void setGetTranscendence(boolean getTranscendence) {
        this.getTranscendence = getTranscendence;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public double getFireCooldown() {
        return fireCooldown;
    }

    public void setFireCooldown(double fireCooldown) {
        this.fireCooldown = fireCooldown;
    }

    public double getTearRange() {
        return tearRange;
    }

    public double getTearSpeed() {
        return tearSpeed;
    }

    public Image getPlayerImage() {
        return playerImage;
    }

    public void setPlayerImage(Image playerImage) {
        this.playerImage = playerImage;
    }

    public GameController getController() {
        return controller;
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }
}