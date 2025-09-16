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
    private static final long INVULNERABILITY_MS = 1000;
    private int health;
    private int maxHealth;
    private double damage;
    private double fireRate; // 射击频率（越低越快）
    private double fireCooldown; // 射击冷却时间
    private double tearRange; // 眼泪（子弹）射程
    private double tearSpeed; // 眼泪（子弹）速度

    private Image playerImage;
    private GameController controller;

    private long lastDamageTime = 0;

    private int redHearts = 3; // 红心容器数量
    private int redHeartPieces = 0; // 红心碎片(每2个组成1个整心)
    private int maxRedHearts;


    private boolean getArrow = false;
    private boolean getOuijaBoard = false;
    private boolean getTranscendence = false;
    private boolean getPiggyBank = false;
    private boolean getCallus = false;
    public static int coins = 0;

    // 受伤判定碰撞盒的缩放因子（0.0-1.0，越小受伤判定范围越小）
    private static final double HITBOX_SCALE = 0.6; // 60%的原始大小

    // 用一个内部类来储存身体部件
    private static class AnimationSet{
        Image[] headFrames;
        Image[] lowerBodyFrames;
    }

    // 动画相关属性

    private Map<Direction,AnimationSet> animations;      // 存储各个方向动画帧
    private Map<Direction, Image> shootHeadFrames;       // 射击时的头部单帧
    private Direction movingDirection;// 玩家当前的朝向
    private Direction facingDirection;// 头的朝向
    private PlayerAnimationState currentState;          // 玩家当前的动画状态

    private double animationTimer;    //帧计时器
    private int currentFrameIndex;   //当前动画帧索引
    private final double FRAME_DURATION = 0.35; // 进一步增加帧持续时间，让腿部动画更慢

    // 无敌帧闪烁效果
    private boolean isFlickering = false; // 是否处于闪烁状态
    private double flickerTimer = 0; // 闪烁计时器
    private boolean showSprite = true; // 是否显示玩家图像
    private static final double FLICKER_INTERVAL = 5; // 闪烁切换间隔

    // 射击头部动画（后坐力）
    private boolean shootingHeadAnimating = false;
    private double shootingHeadAnimTimer = 0.0;
    private static final double SHOOTING_HEAD_ANIM_DURATION = 0.18; // 秒
    private static final double SHOOTING_HEAD_KICKBACK_PX = 6.0;    // 位移像素
    private Direction lastShotDirection = Direction.DOWN;            // 记录上次射击方向
    private boolean isHoldingShoot = false;                          // 是否按住射击键
    
    // 头部朝向稳定性控制
    private double facingDirectionTimer = 0.0;                       // 头部朝向切换计时器
    private static final double FACING_DIRECTION_COOLDOWN = 0.3;     // 头部朝向切换冷却时间（增加到0.3秒）
    private Direction lastMovingDirection = Direction.DOWN;          // 记录上次的移动方向

    public double dur = 0; //用于处理射击帧切换
    public boolean isShootingFrame = false;
    public Random rand = new Random();
    public Player(double x, double y) {
        super(x, y, 64, 64);
        this.maxHealth = 100;
        this.health = maxHealth;

        this.redHearts = 3; // 3颗整心
        this.redHeartPieces = 0; // 0个碎片
        this.maxRedHearts = 3;

        this.damage = 3.5;
        this.speed = 2.1; // 调整移速到2.1
        this.fireRate = 40; // 射击间隔（帧数）
        this.fireCooldown = 0;
        this.tearRange = 300; // 眼泪射程
        this.tearSpeed = 3; // 眼泪速度
        this.dur = 0;

        // 初始化动画状态
        this.movingDirection = Direction.DOWN;
        this.facingDirection = Direction.DOWN;
        this.currentState = PlayerAnimationState.IDLE;

        this.animations = new HashMap<>();
        this.shootHeadFrames = new HashMap<>();
        loadAnimationFrames();    //加载动画
    }

    public enum Direction{
        UP,DOWN,LEFT,RIGHT,IDLE  //idle是静止状态
    }

    public enum PlayerAnimationState{
        IDLE,WALK
    }

    //生命值计算
    public int getTotalHealth() {
        return redHearts * 2 + redHeartPieces;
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
            idleSet.headFrames = new Image[]{ resLoader.loadImage("character/isaac0_back.png") };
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

            // --- 加载射击头部帧（四方向）---
            // 基础单帧：isaac0_shoot_back.png(下)、isaac1_shoot_back.png(右)、isaac2_shoot_back.png(上)、isaac3_shoot_back.png(左)
            shootHeadFrames.put(Direction.DOWN,  resLoader.loadImage("character/isaac0_shoot_back.png"));
            shootHeadFrames.put(Direction.RIGHT, resLoader.loadImage("character/isaac1_shoot_back.png"));
            shootHeadFrames.put(Direction.UP,    resLoader.loadImage("character/isaac2_shoot_back.png"));
            shootHeadFrames.put(Direction.LEFT,  resLoader.loadImage("character/isaac3_shoot_back.png"));
        } catch (Exception e) {
            System.err.println("加载玩家分层动画失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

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

        // 更新射击头部动画计时
        if (shootingHeadAnimating) {
            shootingHeadAnimTimer -= delta;
            if (shootingHeadAnimTimer <= 0) {
                shootingHeadAnimating = false;
                shootingHeadAnimTimer = 0;
            }
        }
        
        // 更新头部朝向切换计时器
        facingDirectionTimer += delta;
        // 处理无敌帧期间的闪烁效果
        long currentTime = System.currentTimeMillis();
        if (isFlickering) {
            // 计算剩余无敌时间
            long invulnRemaining = INVULNERABILITY_MS - (currentTime - lastDamageTime);
            if (invulnRemaining <= 0) {
                // 无敌时间结束，停止闪烁
                isFlickering = false;
                showSprite = true; // 确保最终显示玩家
            } else {
                // 更新闪烁计时器，定时切换显示状态
                flickerTimer += delta;
                if (flickerTimer >= FLICKER_INTERVAL) {
                    showSprite = !showSprite; // 切换显示/隐藏
                    flickerTimer = 0; // 重置计时器
                }
            }
        }
    }

    //根据射击按键，决定头的朝向
    private void handleFacingDirection(InputHandler input) {
        // 记录是否按住任意射击键
        isHoldingShoot = input.isKeyPressed(InputHandler.Key.SHOOT_UP)
                || input.isKeyPressed(InputHandler.Key.SHOOT_DOWN)
                || input.isKeyPressed(InputHandler.Key.SHOOT_LEFT)
                || input.isKeyPressed(InputHandler.Key.SHOOT_RIGHT);

        if (input.isKeyPressed(InputHandler.Key.SHOOT_UP)) {
            facingDirection = Direction.UP;
        } else if (input.isKeyPressed(InputHandler.Key.SHOOT_DOWN)) {
            facingDirection = Direction.DOWN;
        } else if (input.isKeyPressed(InputHandler.Key.SHOOT_LEFT)) {
            facingDirection = Direction.LEFT;
        } else if (input.isKeyPressed(InputHandler.Key.SHOOT_RIGHT)) {
            facingDirection = Direction.RIGHT;
        }
        // 如果没有按射击键，根据移动按键决定头部朝向（而不是跟随移动方向）
        else {
            // 优先检查垂直方向的移动按键
            if (input.isKeyPressed(InputHandler.Key.UP)) {
                facingDirection = Direction.UP;
            } else if (input.isKeyPressed(InputHandler.Key.DOWN)) {
                facingDirection = Direction.DOWN;
            }
            // 然后检查水平方向的移动按键
            else if (input.isKeyPressed(InputHandler.Key.LEFT)) {
                facingDirection = Direction.LEFT;
            } else if (input.isKeyPressed(InputHandler.Key.RIGHT)) {
                facingDirection = Direction.RIGHT;
            }
            // 如果没有按任何移动键，保持当前朝向不变
        }
    }

    //更新动画状态和帧索引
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

                // 把动画集取出来，存到一个变量里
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
                lastShotDirection = Direction.RIGHT;
            } else if (input.isKeyPressed(InputHandler.Key.SHOOT_LEFT)) {
                randAngle += 180.0;
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
                lastShotDirection = Direction.LEFT;
            } else if (input.isKeyPressed(InputHandler.Key.SHOOT_UP)) {
                randAngle += 270.0;
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
                lastShotDirection = Direction.UP;
            } else if (input.isKeyPressed(InputHandler.Key.SHOOT_DOWN)) {
                randAngle += 90.0;
                Bullet bullet = new Bullet(bulletStartX, bulletStartY, 13, 13, damage, tearSpeed, randAngle, controller);
                EntityManager.getInstance().addEntity(bullet);
                hasShot = true;
                lastShotDirection = Direction.DOWN;
            }

            // 如果发生了射击，才重置冷却时间
            if (hasShot) {
                fireCooldown = fireRate;
                // 播放射击音效
                if (controller != null) {
                    controller.playShootSound();
                }

                // 触发头部后坐力动画
                shootingHeadAnimating = true;
                shootingHeadAnimTimer = SHOOTING_HEAD_ANIM_DURATION;
            }
    }

    private void constrainToRoom(Room room) {
        // 限制玩家在房间边界内
        x = Math.max(room.getLeftWall(), Math.min(x, room.getRightWall() - width));
        y = Math.max(room.getTopWall(), Math.min(y, room.getBottomWall() - height));
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive() ||(!showSprite && isFlickering)) return;

        Image lowerBodyFrame = null;
        Image headFrame = null;

        // 获取当前朝向的头部图片（默认待机头）
        AnimationSet faceAnim = animations.get(facingDirection);
        if (faceAnim != null && faceAnim.headFrames != null && faceAnim.headFrames.length > 0) {
            headFrame = faceAnim.headFrames[0];
        } else {
            System.err.println("头部动画未加载，facingDirection: " + facingDirection);
        }

        if (isHoldingShoot) {
//            Image shootHead = shootHeadFrames.get(facingDirection);
//            if (shootHead != null) {
//                headFrame = shootHead;
//            }
            this.dur++;
            if(this.dur %10 == 0) {
                isShootingFrame = !isShootingFrame;
            }
            if (isShootingFrame) {
                Image shootHead = shootHeadFrames.get(facingDirection);
                if(shootHead != null){
                        headFrame = shootHead;
                    }
                //System.out.println(dur+":射击");
            }else{
                //System.out.println(dur+": 非射击");
                AnimationSet currentAnimSet = animations.get(facingDirection);
                if (currentAnimSet != null && currentAnimSet.headFrames.length > 0) {
                    headFrame = currentAnimSet.headFrames[0]; // 取正常头部帧
                }
            }
                //this.dur = this.fireCooldown;
            if(this.dur >=20){this.dur = 0;//
                // System.out.println("重置");
                }
        }else{
            this.dur = 0; // 重置计时器
            isShootingFrame = false; // 重置为非射击帧
//            AnimationSet currentAnimSet = animations.get(facingDirection);
//            if (currentAnimSet != null && currentAnimSet.headFrames.length > 0) {
//                headFrame = currentAnimSet.headFrames[0];
//            }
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
            // 计算射击时的头部后坐力位移
            double headOffsetX = 0.0;
            double headOffsetY = 0.0;
            if (shootingHeadAnimating && SHOOTING_HEAD_ANIM_DURATION > 0) {
                double phase = Math.max(0.0, Math.min(1.0, shootingHeadAnimTimer / SHOOTING_HEAD_ANIM_DURATION));
                // 使用正弦缓动：中间位移最大，首尾为 0
                double magnitude = SHOOTING_HEAD_KICKBACK_PX * Math.sin(Math.PI * (1.0 - phase));
                switch (lastShotDirection) {
                    case RIGHT:
                        headOffsetX -= magnitude; // 向右射击，头部向左回弹
                        break;
                    case LEFT:
                        headOffsetX += magnitude;
                        break;
                    case UP:
                        headOffsetY += magnitude;
                        break;
                    case DOWN:
                        headOffsetY -= magnitude;
                        break;
                    default:
                        break;
                }
            }
            // 绘制带位移的头部
            gc.drawImage(headFrame, x + headOffsetX, y + headOffsetY, 64, 64);
        } else {
            gc.setFill(Color.PINK);
            gc.fillOval(x, y, 64,64);
        }

//先绘制下半身
        if(!isGetTranscendence()){
            if (lowerBodyFrame != null) {
                // 将 96x96 的身体图片，缩小并绘制到 64x32 的区域
                gc.drawImage(lowerBodyFrame, x, y+20, 64, 64);
            } else {
                gc.setFill(Color.BLUE);
                gc.fillRect(x, y,64, 64);
            }
        }
// 再绘制头部
//
//        // 调试：绘制受伤判定碰撞盒（红色半透明矩形）
//        gc.setFill(Color.rgb(255, 0, 0, 0.3)); // 红色，30%透明度
//        gc.fillRect(getHitboxX(), getHitboxY(), getHitboxWidth(), getHitboxHeight());
//
//        // 调试：绘制原始碰撞盒（绿色半透明矩形）
//        gc.setFill(Color.rgb(0, 255, 0, 0.2)); // 绿色，20%透明度
//        gc.fillRect(x, y, width, height);
    }
    // 添加生命值检查，防止负值
    public void takeDamage(int damage) {

        long now = System.currentTimeMillis();
        if (now - lastDamageTime < INVULNERABILITY_MS) return; // 仍处于无敌时间
        if(getPiggyBank){
            double random = rand.nextDouble();
            if(random < 0.2) addCoin(1);
        }
        lastDamageTime = now;// 重置计时

        //无敌帧时闪烁
        isFlickering = true;
        flickerTimer = 0;
        showSprite = false;

        // 将伤害转换为红心碎片单位（1点伤害=1个碎片）
        int damageInPieces = damage;

        // 先扣除红心碎片
        redHeartPieces -= damageInPieces;

        // 如果碎片不够，扣除整颗红心
        while (redHeartPieces < 0) {
            redHearts -= 1;
            redHeartPieces += 2; // 1颗整心=2个碎片

            if (redHearts < 0) {
                redHearts = 0;
                redHeartPieces = 0;
                break;
            }
        }

        // 检查是否死亡
        if (redHearts <= 0 && redHeartPieces <= 0) {
            setAlive(false);
        }

        // 播放受伤音效
        if (controller != null) {
            controller.playHurtSound();
        }
    }


    //治疗方法
    public void heal(int pieces) {
        redHeartPieces += pieces;
        // 转换为整颗红心
        while (redHeartPieces >= 2) {
            if (redHearts < Math.min(maxRedHearts,6)) { // 最多min(maxRedHeart,6)颗红心容器
                redHearts += 1;
                redHeartPieces -= 2;
            } else {
                break;
            }
        }
        if(redHearts == Math.min(maxRedHearts,6)){
             redHeartPieces = 0;
        }
        if (redHeartPieces < 0) {
            redHeartPieces = 0;
        }
    }

    // getter和setter方法
    public int getRedHearts() { return redHearts; }
    public int getRedHeartPieces() { return redHeartPieces; }
    public void setRedHearts(int count) { this.redHearts = count; }
    public void setRedHeartPieces(int pieces) { this.redHeartPieces = pieces; }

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

    public int getMaxRedHearts() {
        return maxRedHearts;
    }

    public void setMaxRedHearts(int maxRedHearts) {
        this.maxRedHearts = maxRedHearts;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        Player.coins = coins;
    }

    public void addCoin(int num) {
        coins += num;
    }

    public boolean isGetPiggyBank() {
        return getPiggyBank;
    }

    public void setGetPiggyBank(boolean getPiggyBank) {
        this.getPiggyBank = getPiggyBank;
    }

    public boolean isGetCallus() {
        return getCallus;
    }

    public void setGetCallus(boolean getCallus) {
        this.getCallus = getCallus;
    }

    // 检查受伤判定的碰撞（使用更小的碰撞盒）
    public boolean collidesWithHitbox(Entity other) {
        // 计算受伤判定碰撞盒的中心位置和尺寸
        double hitboxWidth = width * HITBOX_SCALE;
        double hitboxHeight = height * HITBOX_SCALE;
        double hitboxX = x + (width - hitboxWidth) / 2; // 居中
        double hitboxY = y + (height - hitboxHeight) / 2; // 居中
        
        return hitboxX < other.x + other.width &&
                hitboxX + hitboxWidth > other.x &&
                hitboxY < other.y + other.height &&
                hitboxY + hitboxHeight > other.y;
    }

    // 获取受伤判定碰撞盒的边界（用于调试可视化）
    public double getHitboxX() {
        return x + (width - width * HITBOX_SCALE) / 2;
    }

    public double getHitboxY() {
        return y + (height - height * HITBOX_SCALE) / 2;
    }

    public double getHitboxWidth() {
        return width * HITBOX_SCALE;
    }

    public double getHitboxHeight() {
        return height * HITBOX_SCALE;
    }
}