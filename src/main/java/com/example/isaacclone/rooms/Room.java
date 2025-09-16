package com.example.isaacclone.rooms;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import com.example.isaacclone.entities.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Room {
    private int roomNumber;
    private RoomType type;
    private int leftWall; //左边界x坐标
    private int rightWall;  //右边界x坐标
    private int topWall; //上边界y坐标
    private int bottomWall; //下边界y坐标
    public double centerX;
    public double centerY;
    public static int marginX = 80; //背景偏移量
    public static int marginY = 90; //背景偏移量
    private double width;
    private double height;
    private List<Door> doors;
    private List<Obstacle> obstacles = new ArrayList<>();
    private List<Tool> tools = new ArrayList<>();
    private int totalEnemies;
    public Point pos; //在地图中坐标
    private boolean hasBeenPassed;
    public boolean hasBeenSeen = false; //记录是否在小地图上显示
    private boolean hasGeneratedLoot = false; // 清空奖励标记
    private boolean canGoDeeper = false;
    private double countdownTime = 30.0;
    private boolean isCountdownActive = false;
    private boolean isCountdownFinished = false;
    private boolean hasTriedToGenerateTools = false;

    private int roomScore = 3;
    private int initialScore = 0;
    private double lastScoreCheckTime = 30.0;
    private boolean isScoreCalculated = false;

    public void update() {
        for (Obstacle obstacle : obstacles) {
            obstacle.update();
        }
        for (Tool tool : tools) {
            tool.update();
        }

        // 更新倒计时（仅在NORMAL和BOSS房间且有敌人时激活）
        if ((type == RoomType.NORMAL || type == RoomType.BOSS) && !isCountdownFinished) {
            // 检查是否有敌人，如果有则激活倒计时
            EntityManager entityManager = EntityManager.getInstance();
            int remainingEnemies = entityManager.getEnemies().size();

            if (remainingEnemies > 0 && !isCountdownActive) {
                // 敌人出现时开始倒计时
                isCountdownActive = true;
                lastScoreCheckTime = countdownTime;
            } else if (isCountdownActive && remainingEnemies > 0) {
                // 减少倒计时
                countdownTime -= 1.0 / 60.0;

                // 检查是否应该减少分数（每10秒减少1分）
                if (countdownTime <= lastScoreCheckTime - 10 && roomScore > 0) {
                    roomScore--;
                    lastScoreCheckTime = countdownTime;
                }

                // 检查倒计时是否结束
                if (countdownTime <= 0) {
                    countdownTime = 0;
                    isCountdownFinished = true;
                }
            } else if (remainingEnemies <= 0) {
                // 敌人全部消灭，重置倒计时
                resetCountdown();
            }
        }
    }

    // 房间类型
    public enum RoomType {
        NORMAL,
        TREASURE,
        BOSS,
        SHOP,
        SECRET,
        EMPTY
    }

    public Room(int roomNumber, RoomType type, int left, int right, int top, int bottom) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.leftWall = left;
        this.rightWall = right;
        this.topWall = top;
        this.bottomWall = bottom;
        this.doors = new ArrayList<>();
        this.totalEnemies = 0;
        this.hasBeenPassed = false;
        this.width = rightWall - leftWall;
        this.height = bottomWall - topWall;
        centerX = (getLeftWall() + getRightWall()) / 2.0;
        centerY = (getTopWall() + getBottomWall()) / 2.0;

        // 根据房间类型设置门
        setupDoors();

        setupObstacles();

        //setupTools();
    }

    private void setupDoors() {
        // 随机添加门（至少有一个）
        Random random = new Random();

        // 普通房间至少有两个门
        if (type == RoomType.NORMAL) {
            doors.add(new Door(Direction.TOP));
            doors.add(new Door(Direction.BOTTOM));

            if (random.nextBoolean()) doors.add(new Door(Direction.LEFT));
            if (random.nextBoolean()) doors.add(new Door(Direction.RIGHT));
        }
        // BOSS房间只有一个入口
        else if (type == RoomType.BOSS) {
            doors.add(new Door(Direction.LEFT));
        }
        // 其他类型房间
        else {
            doors.add(new Door(Direction.TOP));
            if (random.nextBoolean()) doors.add(new Door(Direction.BOTTOM));
            if (random.nextBoolean()) doors.add(new Door(Direction.LEFT));
            if (random.nextBoolean()) doors.add(new Door(Direction.RIGHT));

            // 确保至少有一个门
            if (doors.isEmpty()) {
                doors.add(new Door(Direction.RIGHT));
            }
        }
        for (Door door : doors) {
            int doorWidth = 40;
            int doorHeight = 12; // 稍厚，便于触发
            int doorInset = 6;   // 向内墙偏移，避免视觉贴边

            int dx = 0;
            int dy = 0;
            int dw = 0;
            int dh = 0; //图片位置和大小偏移量

            switch (door.getPosition()) {
                case TOP:
                    int topDoorX = (leftWall + rightWall - doorWidth) / 2;
                    door.setX(topDoorX);
                    // 稍微下移，贴内墙但不越界
                    door.setY(topWall + doorInset);
                    door.setWidth(doorWidth);
                    door.setHeight(doorHeight);
                    break;
                case BOTTOM:
                    int bottomDoorX = (leftWall + rightWall - doorWidth) / 2;
                    door.setX(bottomDoorX);
                    // 再往上移一点，避免贴底边显得外置
                    door.setY(bottomWall - doorHeight - doorInset);
                    door.setWidth(doorWidth);
                    door.setHeight(doorHeight);
                    break;
                case LEFT:
                    int leftDoorY = (topWall + bottomWall - doorWidth) / 2;
                    // 向内偏移一点
                    door.setX(leftWall + doorInset);
                    door.setY(leftDoorY);
                    door.setWidth(doorHeight);
                    door.setHeight(doorWidth);
                    break;
                case RIGHT:
                    int rightDoorY = (topWall + bottomWall - doorWidth) / 2;
                    // 向内偏移一点
                    door.setX(rightWall - doorHeight - doorInset);
                    door.setY(rightDoorY);
                    door.setWidth(doorHeight);
                    door.setHeight(doorWidth);
                    break;
            }
        }
    }

    private void setupObstacles() {
        Random random = new Random();
        Obstacle.ObstacleType obstacleType;
        int minObstacles, maxObstacles;
        int damage =0;

        // 设置障碍物数量范围
        switch (type) {
            case EMPTY:
                minObstacles = 0;
                maxObstacles = 0;
                break;
            case SHOP:
                minObstacles = 0;
                maxObstacles = 0;
                break;
            case TREASURE:
                minObstacles = 0;
                maxObstacles = 0;
                break;
            case NORMAL:
                minObstacles = 2;
                maxObstacles = 5;
                break;
            case BOSS:
                minObstacles = 0;
                maxObstacles = 3;
                break;
            default:
                minObstacles = 0;
                maxObstacles = 3;
                break;
        }

        int obstacleCount = random.nextInt(maxObstacles - minObstacles + 1) + minObstacles;

        double obstacleSize = 48;  // 障碍物大小
        double obstacleWidth = 48;
        double obstacleHeight = 48;

        for (int i = 0; i < obstacleCount; i++) {

            double x, y;
            boolean isPositionValid;
            obstacleType = Obstacle.getRandomObstacleType();
            if(obstacleType== Obstacle.ObstacleType.SPINE || obstacleType == Obstacle.ObstacleType.SPINE_ROCK){
                damage = 1;
            }else{
                damage = 0;
            }

            // 循环直到生成合法位置
            do {
                isPositionValid = true;
                // 随机生成位置（基于房间绝对坐标，确保不超出背景内壁）
                x = leftWall + random.nextDouble() * (width - obstacleSize);
                y = topWall + random.nextDouble() * (height - obstacleSize);

                // 检查是否与门重叠 - 增加安全距离并改进检测逻辑
                int safeSize = 120; // 增加安全距离，确保玩家能顺利通过
                for (Door door : doors) {
                    // 根据门的位置计算实际的门区域
                    double doorX, doorY, doorWidth, doorHeight;
                    
                    switch (door.getPosition()) {
                        case TOP:
                            doorX = (leftWall + rightWall - 40) / 2.0;
                            doorY = topWall + 6;
                            doorWidth = 40;
                            doorHeight = 12;
                            break;
                        case BOTTOM:
                            doorX = (leftWall + rightWall - 40) / 2.0;
                            doorY = bottomWall - 12 - 6;
                            doorWidth = 40;
                            doorHeight = 12;
                            break;
                        case LEFT:
                            doorX = leftWall + 6;
                            doorY = (topWall + bottomWall - 40) / 2.0;
                            doorWidth = 12;
                            doorHeight = 40;
                            break;
                        case RIGHT:
                            doorX = rightWall - 12 - 6;
                            doorY = (topWall + bottomWall - 40) / 2.0;
                            doorWidth = 12;
                            doorHeight = 40;
                            break;
                        default:
                            doorX = door.getX();
                            doorY = door.getY();
                            doorWidth = door.getWidth();
                            doorHeight = door.getHeight();
                            break;
                    }

                    // 检测障碍物与门是否碰撞
                    // 确保与门预留出足够的安全距离，让玩家能顺利通过
                    if (x < doorX + doorWidth + safeSize &&
                            x + obstacleSize + safeSize > doorX &&
                            y < doorY + doorHeight + safeSize &&
                            y + obstacleSize + safeSize > doorY) {
                        isPositionValid = false;
                        break;
                    }
                }

                // 检查是否与已生成的障碍物重叠
                if (isPositionValid) {
                    for (Obstacle obs : obstacles) {
                        if (x < obs.getX() + obs.getWidth() &&
                                x + obstacleSize > obs.getX() &&
                                y < obs.getY() + obs.getHeight() &&
                                y + obstacleSize > obs.getY()) {
                            isPositionValid = false;
                            break;
                        }
                    }
                }
            } while (!isPositionValid);

            // 添加合法的障碍物到集合
            obstacles.add(new Obstacle(x, y, obstacleWidth, obstacleHeight, obstacleType, damage));
        }

    }
    public void setupTools() {



        if(type == RoomType.TREASURE){
            Tool.ToolType toolType = Tool.getRandomToolTypeForTreasure();
            if(EntityManager.getInstance().getPlayer().isGetArrow()){
                while(toolType == Tool.ToolType.ARROW){
                    toolType = Tool.getRandomToolTypeForTreasure();
                }
            }
            if(EntityManager.getInstance().getPlayer().isGetOuijaBoard()){
                while(toolType == Tool.ToolType.OUIJA_BOARD){
                    toolType = Tool.getRandomToolTypeForTreasure();
                }
            }
            Tool newTool = new Tool(leftWall + width/2,topWall + height/2,50,50, toolType);
            tools.add(newTool);
       }
        else if(type == RoomType.SHOP){
            Tool.ToolType toolType = Tool.getRandomToolTypeForShop();
            if(EntityManager.getInstance().getPlayer().isGetArrow()){
                while(toolType == Tool.ToolType.ARROW){
                    toolType = Tool.getRandomToolTypeForShop();
                }
            }
            if(EntityManager.getInstance().getPlayer().isGetOuijaBoard()){
                while(toolType == Tool.ToolType.OUIJA_BOARD){
                    toolType = Tool.getRandomToolTypeForShop();
                }
            }
            Tool newTool1 = new Tool(leftWall + width/4,topWall + height/2,50,50, toolType);
            newTool1.setInShop(true);
            tools.add(newTool1);
            Tool newTool2 = new Tool(leftWall + (width/4)*3,topWall + height/2,50,50,Tool.getRandomToolTypeForShop());
            newTool2.setInShop(true);
            tools.add(newTool2);
        }
        else if(type == RoomType.SECRET){
            Tool newTool = new Tool(leftWall + width/2,topWall + height/2,50,50, Tool.getRandomToolTypeForSecret());
            tools.add(newTool);
        }
    }

    // 在房间中生成敌人
    public void spawnEnemies(EntityManager entityManager) {
        // 根据房间类型生成不同数量和类型的敌人
        Random random = new Random();
        int floor = GameController.currentFloor;

        if (type == RoomType.NORMAL) {
            totalEnemies = 2 + random.nextInt(1+floor); // 2-(2+floor)个敌人
        } else if (type == RoomType.BOSS) {
            totalEnemies = 1; // BOSS房间只有一个BOSS
        }
        else if(type == RoomType.EMPTY || type == RoomType.SHOP || type == RoomType.TREASURE) {
            totalEnemies = 0;
        }
        else {
            totalEnemies = random.nextInt(2); // 其他房间0-1个敌人
        }

        // 生成敌人
        for (int i = 0; i < totalEnemies; i++) {
            Enemy.EnemyType enemyType = null;

            // 随机选择敌人类型
            if (type == RoomType.BOSS) {
                // 在房间中心生成BOSS
                double bossX = leftWall + (rightWall - leftWall - 96) / 2; // BOSS宽度96
                double bossY = topWall + (bottomWall - topWall - 96) / 2; // BOSS高度96
                entityManager.addEntity(new BossEnemy(bossX, bossY));
                totalEnemies = 1; // BOSS房间只有一个BOSS
            } else {
                int rand = random.nextInt(10);
                if (rand < 4) {
                    enemyType = Enemy.EnemyType.NORMAL;
                } else if (rand < 6) {
                    enemyType = Enemy.EnemyType.FAST;
                } else if (rand < 7) {
                    enemyType = Enemy.EnemyType.SPIDER_MOTHER;
                } else if (rand < 8) {
                    enemyType = Enemy.EnemyType.DRAGONFLY;
                }else if (rand < 9) {
                    enemyType = Enemy.EnemyType.HOSTHEAD;
                }
                else {
                    enemyType = Enemy.EnemyType.STRONG;
                }
                // 随机位置，但远离中心和墙壁
                double x = leftWall + 50 + random.nextDouble() * (rightWall - leftWall - 100 - 25);
                double y = topWall + 50 + random.nextDouble() * (bottomWall - topWall - 100 - 25);

                // 创建敌人并添加到实体管理器
                entityManager.addEntity(new Enemy(x, y, enemyType));
            }
        }
    }

    // 检查房间是否已清空（所有敌人被消灭）
    public boolean isCleared(EntityManager entityManager) {
        // 检查敌人是否全部消灭
        boolean cleared = entityManager.getEnemies().isEmpty();
        // 如果房间已清空，打开所有门
        if (cleared) {
            for (Door door : doors) {
                door.open();
            }
            if(type == RoomType.BOSS){
                //boss房被清空后，绘制出口
                canGoDeeper = true;
            }
            if(getType() == Room.RoomType.NORMAL && !isHasTriedToGenerateTools()){

                setHasTriedToGenerateTools(true);
                Random random = new Random();
                double rand = random.nextDouble();
                if(rand < 0.05){
                    getTools().add(new Tool(centerX,centerY,30,30,Tool.ToolType.HEART_TWO));
                }else if(rand < 0.15){
                    getTools().add(new Tool(centerX,centerY,30,30,Tool.ToolType.HEART_ONE));
                }else if(rand < 0.3){
                    getTools().add(new Tool(centerX,centerY,30,30,Tool.ToolType.HEART_HALF));
                }else if(rand < 0.65){
                    getTools().add(new Tool(centerX,centerY,30,30,Tool.getRandomToolTypeForCoins()));
                }
            }
            if(getType() == RoomType.BOSS && !isHasTriedToGenerateTools()){
                //BOSS房固定生成1心+2硬币
                setHasTriedToGenerateTools(true);
                Tool newTool1 = new Tool(leftWall + width/4,topWall + height/2,30,30, Tool.ToolType.HEART_ONE);
                tools.add(newTool1);
                Tool newTool2 = new Tool(leftWall + (width/4)*3,topWall + height/2,30,30, Tool.ToolType.COIN_DOUBLE);
                tools.add(newTool2);
            }
        }
        return cleared;
    }

    // 获取剩余敌人数量
    public int getRemainingEnemies(EntityManager entityManager) {
        return entityManager.getEnemies().size();
    }

    // 渲染房间
    public void render(GraphicsContext gc) {

        //拉伸图片
        double canvasWidth = gc.getCanvas().getWidth();
        double canvasHeight = gc.getCanvas().getHeight();
        double stretchFactorWidth = 1.0;
        double stretchFactorHeight = 1.0;
        double angle = 0;
        // 绘制背景
        try {
            String bgPath = "panel/BK0.png"; // 默认背景
            if (type == RoomType.BOSS) {
                bgPath = "panel/BK1.png"; // BOSS房背景
            }
            // 加载图片
            Image backgroundImage = ResLoader.getInstance().loadImage(bgPath);

            if (backgroundImage != null) {
                gc.drawImage(backgroundImage, 0, 0, canvasWidth * stretchFactorWidth, canvasHeight * stretchFactorHeight);
            } else {
                // 如果图片加载失败，可以给一个备用颜色，防止背景是空白
                gc.setFill(Color.DARKGRAY);
                gc.fillRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
            }
        } catch (Exception e) {
            System.out.printf("图片加载有问题");
        }

        // 绘制障碍物
        for (Obstacle obs : obstacles) {
            obs.render(gc);
        }

        //绘制道具
        for(Tool tool : tools) {
            if(tool.isAlive()){
                tool.render(gc);
            }
            tool.renderUI(gc, leftWall, topWall-marginY/5, width, height/4);
            tool.renderCoinNotEnough(gc,leftWall, topWall-marginY/5, width, height/4);
        }

        // 绘制门
        gc.setFill(Color.BROWN);
        for (Door door : doors) {
            int doorWidth = 40;
            int doorHeight = 12; // 稍厚，便于触发
            int doorInset = 6;   // 向内墙偏移，避免视觉贴边

            int dx=0;
            int dy=0;
            int dw=0;
            int dh=0; //图片位置和大小偏移量

            switch (door.getPosition()) {
                case TOP:
                    int topDoorX = (leftWall + rightWall - doorWidth) / 2;
                    door.setX(topDoorX);
                    // 稍微下移，贴内墙但不越界
                    door.setY(topWall + doorInset);
                    door.setWidth(doorWidth);
                    door.setHeight(doorHeight);

                    dw = 22;
                    dh = 28;
                    dx = -doorWidth/3 + doorInset/3;
                    dy = -(doorHeight + dh);
                    if(door.getType()==3||door.getType()==2){dw=dw+20;dh=dh+10;dy = -(doorHeight + dh)+9;}
                    angle = 0;
                    break;
                case BOTTOM:
                    int bottomDoorX = (leftWall + rightWall - doorWidth) / 2;
                    door.setX(bottomDoorX);
                    // 再往上移一点，避免贴底边显得外置
                    door.setY(bottomWall - doorHeight - doorInset);
                    door.setWidth(doorWidth);
                    door.setHeight(doorHeight);

                    dx = -doorWidth/3 + doorInset/3;
                    dy = doorHeight;
                    dw = 22;
                    dh = 28;
                    angle = 180;
                    if(door.getType()==3||door.getType()==2){dy=dy-9;dw=dw+20;dh=dh+10;}
                    break;
                case LEFT:
                    int leftDoorY = (topWall + bottomWall - doorWidth) / 2;
                    // 向内偏移一点
                    door.setX(leftWall + doorInset);
                    door.setY(leftDoorY);
                    door.setWidth(doorHeight);
                    door.setHeight(doorWidth);

                    dx = door.getWidth();
                    dy = 0;
                    dw = -78;
                    dh = 0;
                    angle = 270;
                    if(door.getType()==3||door.getType()==2){dx=9;dw=dw-20;dh=dh+10;}
                    break;
                case RIGHT:
                    int rightDoorY = (topWall + bottomWall - doorWidth) / 2;
                    // 向内偏移一点
                    door.setX(rightWall - doorHeight - doorInset);
                    door.setY(rightDoorY);
                    door.setWidth(doorHeight);
                    door.setHeight(doorWidth);
                    dx = 0;
                    dy = 0 ;
                    dw = 50;
                    dh = 0;
                    if(door.getType()==3||door.getType()==2){dx=-9;dw=dw+20;dh=dh+10;}
                    angle = 90;
                    break;
            }

            if(door.isOpen()){
                drawRotatedImage(gc,door.getOpenImage(),door.getX()+dx ,door.getY()+dy,door.getWidth()+dw,door.getHeight()+dh,angle);
            }else{
                drawRotatedImage(gc,door.getCloseImage(),door.getX()+dx ,door.getY()+dy,door.getWidth()+dw,door.getHeight()+dh,angle);
            }
        }
        //绘制BOSS房出口
        if(type == RoomType.BOSS){
            if(!canGoDeeper){
                gc.drawImage(ResLoader.getInstance().loadImage("ui/rapdoor/rapdoor_close.png"), leftWall + rightWall/2 -25, topWall + bottomWall/2-25, 50, 50);
            }else{
                gc.drawImage(ResLoader.getInstance().loadImage("ui/rapdoor/rapdoor_open.png"), leftWall + rightWall/2 -25, topWall + bottomWall/2-25, 50, 50);
            }

        }
    }
    private void drawRotatedImage(
            GraphicsContext gc,
            Image image,
            double destX,
            double destY,
            double drawWidth,
            double drawHeight,
            double angle
    ) {
        //保存状态
        gc.save();

        //平移到绘制区域的中心
        gc.translate(destX + drawWidth / 2, destY + drawHeight / 2);

        // 旋转
        gc.rotate(angle);

        // 绘制图片并指定大小
        gc.drawImage(
                image,
                -drawWidth / 2,  // 绘制位置X
                -drawHeight / 2, // 绘制位置Y
                drawWidth,       // 绘制宽度
                drawHeight       // 绘制高度
        );

        //恢复状态
        gc.restore();
    }
    // getter方法
    public int getLeftWall() { return leftWall; }
    public int getRightWall() { return rightWall; }
    public int getTopWall() { return topWall; }
    public int getBottomWall() { return bottomWall; }
    public RoomType getType() { return type; }
    public int getRoomNumber() { return roomNumber; }
    public int getTotalEnemies() { return totalEnemies; }
    public void setTotalEnemies(int totalEnemies) {
        this.totalEnemies = totalEnemies;
    }

    public List<Door> getDoors() { return doors; }

    public void setType(RoomType type) {
        this.type = type;
    }

    public Point getPos() {
        return pos;
    }

    public void setPos(Point pos) {
        this.pos = pos;
    }

    public boolean isHasBeenPassed() {
        return hasBeenPassed;
    }

    public void setHasBeenPassed(boolean hasBeenPassed) {
        this.hasBeenPassed = hasBeenPassed;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public List<Tool> getTools() {
        return tools;
    }

    public boolean isHasGeneratedLoot() {
        return hasGeneratedLoot;
    }

    public void setHasGeneratedLoot(boolean hasGeneratedLoot) {
        this.hasGeneratedLoot = hasGeneratedLoot;
    }

    public boolean isCanGoDeeper() {
        return canGoDeeper;
    }

    public void setCanGoDeeper(boolean canGoDeeper) {
        this.canGoDeeper = canGoDeeper;
    }
    // 重置倒计时
    public void resetCountdown() {
        countdownTime = 60.0;
        isCountdownActive = false;
        isCountdownFinished = false;
        lastScoreCheckTime = 30.0;
    }

    // 获取当前剩余倒计时时间（秒）
    public double getCountdownTime() {
        return countdownTime;
    }

    // 检查倒计时是否激活
    public boolean isCountdownActive() {
        return isCountdownActive;
    }

    // 检查倒计时是否结束
    public boolean isCountdownFinished() {
        return isCountdownFinished;
    }

    // 切换房间时重置倒计时
    public void onRoomEnter() {
        resetCountdown();
    }

    // 获取当前房间分数
    public int getRoomScore() {
        return roomScore;
    }

    public boolean isHasTriedToGenerateTools() {
        return hasTriedToGenerateTools;
    }

    public void setHasTriedToGenerateTools(boolean hasTriedToGenerateTools) {
        this.hasTriedToGenerateTools = hasTriedToGenerateTools;
    }

    // 结算房间分数并重置
    public int CountScore() {
        int finalScore = roomScore;
        roomScore = initialScore;
        return finalScore;
    }
}
