package com.example.isaacclone.entities;

import com.example.isaacclone.AnimationRenderer;
import com.example.isaacclone.GameController;
import com.example.isaacclone.rooms.Room;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.ResLoader;
import javafx.animation.Timeline;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BossEnemy extends Enemy {
    // BOSS状态枚举
    private enum BossState {
        ATTACKING,
        MOVING,
        PREPARING_ATTACK
    }

    // 攻击类型枚举
    private enum AttackType {
        CIRCLE_SHOT, // 环形射击
        VARIABLE_SPEED_CHARGE, // 变速逼近
        ARC_SHOT_WHILE_MOVING // 移动弧形射击
    }

    private BossState currentState;
    private AttackType currentAttack;
    private Random random;
    private double attackCooldown;
    private double attackPrepareTime;
    private double stateTimer;
    private double speedMultiplier; // 用于变速移动
    private int phase; // BOSS阶段
    private double circleAttackStartX;
    private double circleAttackStartY;
    public List<Image> images1 = new ArrayList<>();
    public boolean isAnimPlaying = false;
    private Timeline attackAnimTimeline; // 攻击动画的Timeline
    private ImageView attackAnimView; // 动画视图

    // 攻击参数
    private static final double ATTACK_COOLDOWN = 40.0; // 攻击间隔
    private static final double PREPARE_TIME = 2.0; // 攻击准备时间
    private static final double PHASE_TRANSITION_HEALTH = 30 + GameController.currentFloor * 15; // 第二阶段切换血量

    public BossEnemy(double x, double y) {
        super(x, y, EnemyType.BOSS);
        this.currentState = BossState.MOVING;
        this.random = new Random();
        this.attackCooldown = 0;
        this.attackPrepareTime = 0;
        this.stateTimer = 0;
        this.speedMultiplier = 1.0;
        this.phase = 1;
        images1.add(ResLoader.getInstance().loadImage("monster/boss/steven_0.png"));
        images1.add(ResLoader.getInstance().loadImage("monster/boss/steven_1.png"));
        images1.add(ResLoader.getInstance().loadImage("monster/boss/steven_2.png"));
        images1.add(ResLoader.getInstance().loadImage("monster/boss/steven_3.png"));
        images1.add(ResLoader.getInstance().loadImage("monster/boss/steven_4.png"));
        images1.add(ResLoader.getInstance().loadImage("monster/boss/steven_5.png"));
    }


    @Override
    public void update(double delta, InputHandler input, Room room) {
        // 检查血量，切换阶段
        checkPhaseTransition();

        // 根据当前状态更新
        switch (currentState) {
            case MOVING:
                updateMoving(delta, room);
                break;
            case PREPARING_ATTACK:
                updatePreparingAttack(delta);
                break;
            case ATTACKING:
                updateAttacking(delta, room);
                break;
        }

        // 检查与玩家的碰撞
        checkPlayerCollision();

        // 确保在房间内
        constrainToRoom(room);
    }

    private void checkPhaseTransition() {
        // 当血量低于50%时进入第二阶段
        if (health <= PHASE_TRANSITION_HEALTH && phase == 1) {
            phase = 2;
            // 第二阶段提升速度和伤害
            speed *= 1.2;
            damage *= 1.5;
        }
    }

    private void updateMoving(double delta, Room room) {
        stateTimer += delta;
        attackCooldown += delta;

        // 随机变速移动实现
        if (stateTimer >= 1.0) { // 每秒改变一次速度
            stateTimer = 0;
            // 0.5到1.8
            speedMultiplier = 0.5 + random.nextDouble() * 1.3;
            // 第二阶段: 0.5到2.3
            if (phase == 2) {
                speedMultiplier = 0.5 + random.nextDouble() * 1.8;
            }
        }

        // 向玩家移动
        Player player = EntityManager.getInstance().getPlayer();
        if (player != null && player.isAlive()) {
            double dx = player.getX() - x;
            double dy = player.getY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance > 100) { // 距离较远时快速靠近
                dx /= distance;
                dy /= distance;
                x += dx * speed * speedMultiplier * delta;
                y += dy * speed * speedMultiplier * delta;
            } else { // 距离较近时小幅移动
                dx /= distance;
                dy /= distance;
                x += dx * speed * 0.5 * speedMultiplier * delta;
                y += dy * speed * 0.5 * speedMultiplier * delta;
            }
        }

        // 攻击冷却结束，准备攻击
        if (attackCooldown >= ATTACK_COOLDOWN) {
            prepareAttack();
        }
    }

    private void prepareAttack() {
        currentState = BossState.PREPARING_ATTACK;
        attackPrepareTime = PREPARE_TIME;
        // 随机选择一种攻击方式
        currentAttack = AttackType.values()[random.nextInt(AttackType.values().length)];
        // 第二阶段准备时间缩短
        if (phase == 2) {
            attackPrepareTime *= 0.7;
        }
    }

    private void updatePreparingAttack(double delta) {
        attackPrepareTime -= delta;

        // 准备结束，开始攻击
        if (attackPrepareTime <= 0) {
            currentState = BossState.ATTACKING;
            stateTimer = 0;
            executeAttack();
        }
    }

    private void updateAttacking(double delta, Room room) {
        stateTimer += delta;

        // 根据不同攻击类型持续时间不同
        double attackDuration = 2.0;
        if (currentAttack == AttackType.ARC_SHOT_WHILE_MOVING) {
            attackDuration = 3.0;
//            if (stateTimer <= delta && !isAnimPlaying) {
//                startArcAttackAnimation();
//            }
            //TODO
            // 待完善:同步动画位置（随BOSS移动）
//            if (isAnimPlaying && attackAnimView != null) {
//                attackAnimView.setX(x); // 同步BOSS的X坐标
//                attackAnimView.setY(y); // 同步BOSS的Y坐标
//            }

            // 攻击结束：停止动画并重置状态
//            if (stateTimer >= attackDuration) {
//                stopArcAttackAnimation();
//                currentState = BossState.MOVING; // 回到移动状态
//                stateTimer = 0;
//                isAnimPlaying = false;
//            }
            // 移动中攻击时继续移动
            //moveTowardsPlayer(delta, room);
        }else if(currentAttack == AttackType.CIRCLE_SHOT){
                attackDuration = 20.0;
                this.x = circleAttackStartX;
                this.y = circleAttackStartY;
            }

        // 攻击结束，回到移动状态
        if (stateTimer >= attackDuration) {
            currentState = BossState.MOVING;
            attackCooldown = 0;
            stateTimer = 0;
            speedMultiplier = 1.0; //重置速度乘数
        }
    }

    private void executeAttack() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player == null || !player.isAlive()) return;

        switch (currentAttack) {
            case CIRCLE_SHOT:
                executeCircleShot();
                break;
            case VARIABLE_SPEED_CHARGE:
                executeVariableSpeedCharge();
                break;
            case ARC_SHOT_WHILE_MOVING:
                executeArcShotWhileMoving();
                break;
        }
    }

    //原地发射一圈子弹
    private void executeCircleShot() {
        circleAttackStartX = this.x;
        circleAttackStartY = this.y;

        speedMultiplier = 0;
        int bulletCount = 12; // 12发子弹一圈
        double angleStep = 360.0 / bulletCount;
        double bulletSpeed = 2.5;
        double bulletDamage = 1; //子弹伤害

        for (int i = 0; i < bulletCount; i++) {
            double angle = Math.toRadians(i * angleStep);
            double dirX = Math.cos(angle);
            double dirY = Math.sin(angle);

            // 在BOSS中心生成子弹
            EnemyBullet bullet = new EnemyBullet(
                    x + width/2 - 5,
                    y + height/2 - 5,
                    10, 10,
                    bulletDamage,
                    bulletSpeed,
                    dirX, dirY,
                    this
            );

            EntityManager.getInstance().addEntity(bullet);
        }
        this.x = circleAttackStartX;
        this.y = circleAttackStartY;
    }

    // 向玩家移动
    private void executeVariableSpeedCharge() {
        // 设置更极端的速度变化
        speedMultiplier = 1.5 + random.nextDouble() * 1.5;
    }

    // 边移动边以朝向玩家的一个弧形范围发射一排子弹
    private void executeArcShotWhileMoving() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player == null) return;

        // 计算朝向玩家的角度
        double dx = player.getX() - x;
        double dy = player.getY() - y;
        double angleToPlayer = Math.atan2(dy, dx) * 180 / Math.PI;

        int bulletCount = 5; // 一排5发子弹
        double arcAngle = 40; // 弧形角度
        double startAngle = angleToPlayer - arcAngle/2;
        double angleStep = arcAngle / (bulletCount - 1);
        double bulletSpeed = 2.0;
        double bulletDamage = 1;

        for (int i = 0; i < bulletCount; i++) {
            double angle = Math.toRadians(startAngle + i * angleStep);
            double dirX = Math.cos(angle);
            double dirY = Math.sin(angle);

            EnemyBullet bullet = new EnemyBullet(
                    x + width/2 - 5,
                    y + height/2 - 5,
                    10, 10,
                    bulletDamage,
                    bulletSpeed,
                    dirX, dirY,
                    phase == 2, // 第二阶段子弹带追踪
                    this
            );

            EntityManager.getInstance().addEntity(bullet);
        }
    }
    //TODO
    private void startArcAttackAnimation() {
        System.out.println("尝试BOSS动画");
        //获取动画父容器
        Pane gamePane = EntityManager.getInstance().getPlayer().getGameController().getGamePane();
        //调用AnimationRenderer渲染动画
        attackAnimTimeline = AnimationRenderer.renderAnimation(
                gamePane,
                images1, // 你的BOSS弧形攻击动画帧列表
                x, y, // 初始位置（BOSS当前坐标）
                width, height, // 动画尺寸（与BOSS碰撞箱一致）
                Duration.millis(10) // 帧间隔时间（秒）
        );

        // 保存动画视
        attackAnimView = (ImageView) gamePane.getChildren().get(gamePane.getChildren().size() - 1);

        // 标记动画正在播放
        isAnimPlaying = true;
    }
    // 停止弧形攻击动画
    private void stopArcAttackAnimation() {
        if (attackAnimTimeline != null) {
            attackAnimTimeline.stop(); // 停止动画时间线
        }
        // 从容器中移除动画视图
        if (attackAnimView != null && attackAnimView.getParent() != null) {
            ((Pane) attackAnimView.getParent()).getChildren().remove(attackAnimView);
        }
        // 重置变量
        attackAnimTimeline = null;
        attackAnimView = null;
    }
    @Override
    public void render(GraphicsContext gc) {
        // 动画播放时，不绘制默认图像
        if (!isAnimPlaying) {
            super.render(gc); // 非攻击状态使用父类渲染逻辑
        }
        // 绘制生命值条
        gc.setFill(Color.RED);
        double healthBarWidth = (health / (double)type.health) * width;
        gc.fillRect(x, y - 5, healthBarWidth, 3);
    }

    @Override
    public void takeDamage(double damage) {
        super.takeDamage(damage);
        //TODO:添加boss受伤和死亡逻辑
        if (health <= 0) {
            // BOSS死亡逻辑，例如掉落道具等
        }
    }
}