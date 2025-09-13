package com.example.isaacclone;


import com.example.isaacclone.rooms.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import com.example.isaacclone.entities.EntityManager;
import com.example.isaacclone.entities.Player;
import com.example.isaacclone.input.InputHandler;
//新增import语句
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.net.URL;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import javafx.animation.FadeTransition;

import java.util.List;


public class GameController {
    @FXML private AnchorPane gamePane;
    @FXML private Canvas gameCanvas;
    @FXML private Label healthLabel;
    @FXML private Label speedLabel;
    @FXML private Label tearsLabel;
    @FXML private Label rangeLabel;
    @FXML private Label floorsLabel;
    @FXML private Label enemiesLabel;
    @FXML private Label countdownLabel;
    @FXML private Label scoreLabel;
    @FXML private Label coinLabel;

    public static String[] imgStr = new String[]{
            "obstacle/spine0_back.jpg",
            "obstacle/spine0_front.jpg",
            "obstacle/stone0_back.jpg",
            "obstacle/stone0_front.jpg",
            "obstacle/stone.png",
            "obstacle/spine.png",
            "bullet/bullet0_back.png",
            "prop/arrow.png",
            "prop/milk.png",
            "prop/ouija_board.png",
            "prop/sad_onion.png",
            "prop/steven.png",
            "prop/transcendence.png",
            "prop/heart_one.png",
            "prop/heart_half.png",
            "prop/heart_two.png",
            "ui/minimap_icons.png",
            "ui/minimap_icons/boss.png",
            "ui/minimap_icons/shop.png",
            "ui/minimap_icons/treasure.png",
            "ui/minimap_icons/secret.png",
            "ui/minimap_icons/now.png",
            "ui/rapdoor/rapdoor_close.png",
            "ui/rapdoor/rapdoor_open.png",
            "ui/doors/bossdoor_open.png",
            "ui/doors/bossdoor_open_full.png",
            "ui/doors/bossdoor_close.png",
            "ui/doors/bossdoor_open.png",
            "ui/doors/normaldoor_open.png",
            "ui/doors/normaldoor_close.png",
            "ui/doors/shopdoor_open.png",
            "ui/doors/shopdoor_close.png",
            "ui/doors/treasuredoor_open.png",
            "ui/doors/treasuredoor_close.png",
            "ui/doors/secretdoor_open.png",
            "ui/doors/secretdoor_close.png",
            "monster/boss/steven_0.png",
            "icons/Isaac.png",
            "prop/coin.png",
            "prop/coin_double.png"
    };

    public static int sceneWidth = 800; //窗口分辨率
    public static  int sceneHeight = 600;
    public static  int currentFloor = 1; //当前层数

    // 添加红心图片资源
    private Image fullHeart;
    private Image halfHeart;
    private Image emptyHeart;
    public static Image icon = ResLoader.getInstance().loadImage("icons/Isaac.png");


    public static GraphicsContext gc;
    private static EntityManager entityManager;
    private static ResLoader resLoader;
    private InputHandler inputHandler;
    private static Room currentRoom;
    private boolean isRunning;
    public static Player player;
    private boolean isGameOver = false;
    private MapGenerator mapGenerator;
    private List<Room> allRooms;
    // 小地图相关变量
    private boolean isMapVisible = true;  //小地图是否可见
    private final int MINI_MAP_SIZE = 150;  //小地图尺寸
    private final int ROOM_CELL_SIZE = 18;  //房间单元格大小
    private final int MAP_MARGIN = 10;      //小地图与界面边缘间距
    // 添加以下成员变量
    private Stage pauseStage;
    private boolean isPaused = false;
    private MediaPlayer roomMusicPlayer; // 房间背景音乐播放器
    private boolean isMusicPlaying = false;
    private double musicVolume = 0.5;
    private MediaPlayer deathSoundPlayer; // 死亡音效播放器
    private MediaPlayer hurtSoundPlayer; // 受伤音效播放器
    private MediaPlayer shootBreakSoundPlayer;
    private int previousHealth = -1; // 上一帧的玩家生命值，初始为-1表示未初始化
    private MediaPlayer shootSoundPlayer; // 射击音效播放器
    private ImageView testamentImageView; // 死亡时显示的图像视图
    private boolean testamentVisible = false; // 死亡图像是否可见
    private Stage stage;
    private MediaPlayer getPropSoundPlayer;
    private int totalScore = 0;
    private static int addTime =0;

    // 添加 getter 和 setter 方法
    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void initialize() {
        // 初始化画布
        gc = gameCanvas.getGraphicsContext2D();

        // 初始化游戏组件
        inputHandler = new InputHandler();
        entityManager = EntityManager.getInstance();
        resLoader = ResLoader.getInstance();
        currentRoom = RoomGenerator.generateRandomRoom();
        mapGenerator = new MapGenerator();

        //资源预加载
        resPreLoad();
        
        // 初始化死亡图像视图
        initTestamentView();

        //初始化红心
        loadHeartImages();

        // 创建玩家,确报玩家在中心

        //定义玩家的尺寸
        final double playerWidth = 64;
        final double playerHeight = 64;

        // 计算出能让玩家视觉居中的左上角坐标
        double startX = ((currentRoom.getLeftWall() + currentRoom.getRightWall()) / 2.0) - (playerWidth / 2.0);
        double startY = ((currentRoom.getTopWall() + currentRoom.getBottomWall()) / 2.0) - (playerHeight / 2.0);

        // 在这个计算好的坐标上创建玩家
        player = new Player(startX, startY);
        player.setGameController(this);
        entityManager.addEntity(player);

        allRooms = mapGenerator.generateMap(1); // 生成第一层地图
        currentRoom = mapGenerator.getStartRoom(); // 设置起始房间

        // 生成房间内的敌人
        currentRoom.spawnEnemies(entityManager);

        // 注册输入监听
        setupInputHandling();

        // 启动游戏循环
        startGameLoop();

        // 点击面板时重新获取焦点

        gamePane.setOnMouseClicked(event -> {
                if(!isPaused) {
                    gamePane.requestFocus();
                    System.out.println("面板已获取焦点");
                }
        });

        // 播放房间背景音乐
        playRoomMusic();
    }

    private void resPreLoad() {
        resLoader.preloadImage(imgStr);
    }

    // 在initialize()方法中加载红心图片
    private void loadHeartImages() {
        try {
            fullHeart = resLoader.loadImage("panel/health0_back.png");
            halfHeart = resLoader.loadImage("panel/health1_back.png");
            emptyHeart = resLoader.loadImage("panel/health2_back.png");
        } catch (Exception e) {
            System.err.println("加载生命值图片失败: " + e.getMessage());
        }
    }

    // 在render()方法中添加红心渲染逻辑
    private void renderHearts() {
        if (player == null) return;

        int totalHearts = player.getRedHearts();
        int heartPieces = player.getRedHeartPieces();
        int heartSize = 32; // 红心图片尺寸
        int startX = 20;
        int startY = 20;

        // 渲染整颗红心
        for (int i = 0; i < totalHearts; i++) {
            gc.drawImage(fullHeart, startX + i * heartSize, startY, heartSize, heartSize);
        }

        // 渲染半颗红心
        if (heartPieces > 0) {
            gc.drawImage(halfHeart, startX + totalHearts * heartSize, startY, heartSize, heartSize);
        }

        // 渲染空的心形容器
        int maxHearts = player.getMaxRedHearts();
        int emptyStart = totalHearts + (heartPieces > 0 ? 1 : 0);
        for (int i = emptyStart; i < maxHearts; i++) {
            gc.drawImage(emptyHeart, startX + i * heartSize, startY, heartSize, heartSize);
        }
    }




    // 返回开始界面
    private void returnToStartView() {
        try {
            // 清理资源
            cleanup();

            // 获取当前舞台
            Stage stage = (Stage) gamePane.getScene().getWindow();

            // 加载开始界面
            FXMLLoader loader = new FXMLLoader(getClass().getResource("start-view.fxml"));
            Parent root = loader.load();

            //获取控制器并设置舞台引用
            StartViewController controller = loader.getController();
            controller.setStage(stage);

            // 切换场景
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("以撒的结合 复刻版");
        } catch (Exception e) {
            System.err.println("加载开始界面失败: " + e.getMessage());
        }
    }

    private void setupInputHandling() {
        // 设置按键监听
        gamePane.setOnKeyPressed(this::handleKeyPress);
        gamePane.setOnKeyReleased(this::handleKeyRelease);
        gamePane.setFocusTraversable(true); // 允许面板获取焦点
        gamePane.requestFocus(); // 确保面板能接收键盘输入
    }

    private void startGameLoop() {
        isRunning = true;

        // 游戏循环线程
        new Thread(() -> {
            long lastTime = System.nanoTime();
            double nsPerUpdate = 1_000_000_000.0 / 60.0; // 60 FPS

            while (isRunning) {
                long now = System.nanoTime();
                double delta = (now - lastTime) / nsPerUpdate;

                // 更新游戏
                update(delta);
                // 渲染画面
                render();

                lastTime = now;

                long sleepTime = (long)((lastTime - System.nanoTime() + nsPerUpdate)/1_000_000);
                // 控制循环速度
                if (sleepTime > 0) {
                    try {
                        Thread.sleep(sleepTime);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }).start();
    }

    // 修改update方法，添加暂停逻辑
    private void update(double delta) {
        if (isPaused) { // 如果游戏暂停，不更新游戏状态
            return;
        }

        if (!isGameOver) {
            entityManager.update(delta, inputHandler, currentRoom);
            currentRoom.update();

            // 检查玩家是否死亡
            if (player != null && !player.isAlive()) {
                isGameOver = true;
                stopRoomMusic(); // 玩家死亡时停止音乐
                playDeathSound(); // 播放死亡音效
                showTestamentImage(); // 显示死亡图像并播放淡入动画
            }

            // 检查玩家是否受伤（生命值减少）
            else if (player != null && player.isAlive()) {
                int currentHealth = player.getHealth();
                // 如果是第一次更新或者生命值减少了
                if (previousHealth == -1) {
                    // 第一次更新，记录当前生命值
                    previousHealth = currentHealth;
                } else if (currentHealth < previousHealth && currentHealth > 0) {
                    // 生命值减少且大于0，播放受伤音效
                    playHurtSound();
                    previousHealth = currentHealth;
                } else if (currentHealth > previousHealth) {
                    // 生命值增加，更新记录
                    previousHealth = currentHealth;
                }
            }

            // 检查房间是否清空
            if (currentRoom.isCleared(entityManager)) {
                // 房间清空时结算分数（仅对NORMAL和BOSS房间）
                if (currentRoom.getType() == Room.RoomType.NORMAL || currentRoom.getType() == Room.RoomType.BOSS) {
                    if(addTime ==0){
                    int roomScore = currentRoom.CountScore();
                    totalScore += roomScore;
                    //System.out.println("房间分数: " + roomScore + ", 总分: " + totalScore);
                }addTime++;
                }
            }
        } else {
            // 游戏结束时检测重启按键
            if (inputHandler.isKeyPressed(InputHandler.Key.RESTART)) {
                resetGame();
            }
        }
        // 检查房间是否清空
        if (currentRoom.isCleared(entityManager)) {
            //进入门切换房间
            for(Door door:currentRoom.getDoors()){
                if(door.touchDoor(player)){
                    GameController.enterRoom(door.connectedRooms.get(door.getPosition()),door);
                }
            }
            //在BOSS房进入出口切换下一层
            if(currentRoom.isCanGoDeeper() && currentRoom.getType() == Room.RoomType.BOSS){
                if(checkTouchRapdoor(currentRoom.getLeftWall() + currentRoom.getRightWall()/2 -25, currentRoom.getTopWall() + currentRoom.getBottomWall()/2-25, 50, 50)){
                    goToNextFloor();
                }
            }
        }
        // 检查倒计时是否结束
        if ((currentRoom.getType() == Room.RoomType.NORMAL || currentRoom.getType() == Room.RoomType.BOSS) &&
                currentRoom.isCountdownFinished() && !currentRoom.isCleared(entityManager)) {
            // 倒计时结束时结算分数
            int roomScore = currentRoom.CountScore();
            totalScore += roomScore;
            System.out.println("房间分数: " + roomScore + ", 总分: " + totalScore);
        }

        // 更新UI信息
        updateHUD();
    }

    private void render() {
        // 确保所有渲染操作在JavaFX应用程序线程中执行
        Platform.runLater(() -> {
            // 清空画布
            gc.setFill(Color.BLACK);
            gc.fillRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());

            // 渲染房间
            currentRoom.render(gc);

            // 渲染所有实体
            entityManager.render(gc);

            renderHearts(); // 添加红心渲染

            if(isMapVisible){
                renderMiniMap();
            }
        });
    }

    private void updateHUD() {

        // 使用Platform.runLater()将UI操作提交到FX应用线程
        Platform.runLater(() -> {
            //更新分数
            scoreLabel.setText("Score: " + totalScore);
            coinLabel.setText("Coins: " + player.getCoins());
            speedLabel.setText("Speed: " + String.format("%.1f", player.getSpeed()));

            //字体颜色
            String pixelStyle = "-fx-font-family: 'Press Start 2P'; -fx-font-size: 16px; -fx-text-fill: white;";
            healthLabel.setStyle(pixelStyle);
            speedLabel.setStyle(pixelStyle);
            tearsLabel.setStyle(pixelStyle);
            rangeLabel.setStyle(pixelStyle);
            countdownLabel.setStyle(pixelStyle);
            floorsLabel.setStyle(pixelStyle);
            enemiesLabel.setStyle(pixelStyle);
            scoreLabel.setStyle(pixelStyle);
            coinLabel.setStyle(pixelStyle);

            //伤害
            healthLabel.setText("Damage: " + String.format("%.2f", player.getDamage()));

            //射速
            double tps = 30.0 / player.getFireRate();
            tearsLabel.setText("Tears: " + String.format("%.2f", tps));

            //射程
            rangeLabel.setText("Range: " + (int) player.getTearRange());

            //倒计时
            if ((currentRoom.getType() == Room.RoomType.NORMAL || currentRoom.getType() == Room.RoomType.BOSS)
                    && currentRoom.isCountdownActive()) {
                int sec = (int) Math.ceil(currentRoom.getCountdownTime());
                countdownLabel.setText("Time: " + sec + "s");
            } else {
                countdownLabel.setText("");
            }

            // 显示当前房间可获得的分数
            int currentRoomScore = currentRoom.getRoomScore();
            int remainingEnemies = currentRoom.getRemainingEnemies(entityManager);
            if(remainingEnemies > 0&& (currentRoom.getType() == Room.RoomType.NORMAL || currentRoom.getType() == Room.RoomType.BOSS)) {
                scoreLabel.setText("Score: " + totalScore + " (+" + currentRoomScore + ")");
            }else{
                scoreLabel.setText("Score:" + totalScore);
            }
            //敌人计数
            enemiesLabel.setText("Enemy: " + currentRoom.getRemainingEnemies(entityManager)
                    + "/" + currentRoom.getTotalEnemies());
            floorsLabel.setText("Floor: "+currentFloor);
        });
    }

    // 修改handleKeyPress方法，添加ESC键处理
    private void handleKeyPress(KeyEvent event) {
        inputHandler.handleKeyPress(event);
        //任何时候按下R键都能够重启游戏
        if(event.getCode() == KeyCode.R){
            resetGame();
            return;
        }

        // 处理ESC键：暂停游戏或继续游戏
        if (event.getCode() == KeyCode.ESCAPE) {
            if (!isGameOver) {
                if (!isPaused) {
                    pauseGame();
                } else {
                    // 在暂停状态下再按ESC键继续游戏
                    gamePane.getChildren().removeIf(node -> node instanceof PixelPausePane);
                    isPaused = false;
                    playRoomMusic();
                    gamePane.requestFocus();
                }
            }
            return; // 避免重复处理
        }

        // 处理小地图显示
        if (event.getCode().equals(inputHandler.getKeyMap().get(InputHandler.Key.MAP_TOGGLE))) {
            if(!isPaused){
                isMapVisible = !isMapVisible;
            }
        }
        
        // 游戏结束时检测空格键返回开始界面
        if (isGameOver && event.getCode() == KeyCode.SPACE && testamentVisible) {
            returnToStartView();
        }
    }

    // 添加暂停游戏方法
    private void pauseGame() {
        isPaused = true;
        stopRoomMusic();

        // 创建像素暂停面板
        PixelPausePane pausePane = new PixelPausePane(gamePane.getWidth(), gamePane.getHeight());
        pausePane.setOnResume(() -> {
            gamePane.getChildren().remove(pausePane);
            isPaused = false;
            playRoomMusic();
            gamePane.requestFocus(); // 恢复游戏时重新获取焦点
        });
        pausePane.setOnExit(() -> {
            gamePane.getChildren().remove(pausePane);
            exitGame();
        });

        // 全屏遮盖（居中）
        pausePane.setPrefSize(gamePane.getWidth(), gamePane.getHeight());
        StackPane.setAlignment(pausePane, javafx.geometry.Pos.CENTER);
        gamePane.getChildren().add(pausePane);
        pausePane.show();   // 抢焦点
    }

    // 添加继续游戏方法
    public void resumeGame() {
        isPaused = false;
        gamePane.requestFocus(); // 重新获取焦点以接收输入
        playRoomMusic(); // 继续游戏时恢复音乐
    }

    // 添加退出游戏方法
    public void exitGame() {
        stopRoomMusic(); // 退出游戏时停止音乐
        Platform.exit();
        System.exit(0);
    }


    private void handleKeyRelease(KeyEvent event) {
        inputHandler.handleKeyRelease(event);
    }

    //确保正确隐藏死亡图像
    private void resetGame() {
        isGameOver = false;
        isPaused = false;
        totalScore = 0;
        
        // 隐藏死亡图像
        if (testamentImageView != null) {
            Platform.runLater(() -> {
                testamentImageView.setVisible(false);
                testamentVisible = false;
            });
        }
        
        //停止所有音效
        stopRoomMusic();
        if(deathSoundPlayer != null) deathSoundPlayer.stop();
        if(hurtSoundPlayer != null) hurtSoundPlayer.stop();
        if(shootSoundPlayer != null) shootSoundPlayer.stop();
        if(shootBreakSoundPlayer != null) shootBreakSoundPlayer.stop();

        // 重置房间编号
        RoomGenerator.resetRoomNumbering();

        // 清空所有实体
        entityManager.clearAll();

        // 生成新房间
        mapGenerator.clearMap();
        allRooms = mapGenerator.generateMap(1); // 生成第一层地图
        currentRoom = mapGenerator.getStartRoom(); // 设置起始房间
        currentFloor = 1;

        // 创建新玩家
        //System.out.println(entityManager.getPlayer() == null);
        player = new Player(300 + Room.marginX, 200 + Room.marginY);
        player.setCoins(0);
        player.setSpeed(2.5);
        player.setTearSpeed(3);
        player.setGameController(this);
        entityManager.addEntity(player);

        // 生成新房间的敌人
        //currentRoom.spawnEnemies(entityManager);

        //重新播放音乐
        playRoomMusic();

        //刷新ui
        updateHUD();
    }

    //进入房间
    public static void enterRoom(Room newRoom, Door comingDoor) {
        // 清除旧房间的敌人和子弹
        entityManager.clearNonPlayerEntities();

        // 更新当前房间引用
        currentRoom = newRoom;

        addTime = 0;

        // 设置玩家位置
        Player player = entityManager.getPlayer();
        if (player != null) {
            double spawnX, spawnY;
            int doorOffset = 25; // 玩家与门的距离偏移量

            if (comingDoor == null) {
                // 无来源门时居中放置
                spawnX = (currentRoom.getLeftWall() + currentRoom.getRightWall() - player.getWidth()) / 2;
                spawnY = (currentRoom.getTopWall() + currentRoom.getBottomWall() - player.getHeight()) / 2;
            } else {
                // 根据来源门位置计算出生点
                switch (comingDoor.getPosition().getOpposite()) {
                    case LEFT:
                        // 从左门进入，出生在左门右侧
                        spawnX = currentRoom.getLeftWall() + doorOffset;
                        // 垂直居中于左门位置
                        spawnY = (currentRoom.getTopWall() + currentRoom.getBottomWall() - player.getHeight()) / 2;
                        break;
                    case RIGHT:
                        // 从右门进入，出生在右门左侧
                        spawnX = currentRoom.getRightWall() - player.getWidth() - doorOffset;
                        // 垂直居中于右门位置
                        spawnY = (currentRoom.getTopWall() + currentRoom.getBottomWall() - player.getHeight()) / 2;
                        break;
                    case TOP:
                        // 从上门进入，出生在上门下方
                        spawnY = currentRoom.getTopWall() + doorOffset;
                        // 水平居中于上门位置
                        spawnX = (currentRoom.getLeftWall() + currentRoom.getRightWall() - player.getWidth()) / 2;
                        break;
                    case BOTTOM:
                        // 从下门进入，出生在下门上方
                        spawnY = currentRoom.getBottomWall() - player.getHeight() - doorOffset;
                        // 水平居中于下门位置
                        spawnX = (currentRoom.getLeftWall() + currentRoom.getRightWall() - player.getWidth()) / 2;
                        break;
                    default:
                        // 默认居中
                        spawnX = (currentRoom.getLeftWall() + currentRoom.getRightWall() - player.getWidth()) / 2;
                        spawnY = (currentRoom.getTopWall() + currentRoom.getBottomWall() - player.getHeight()) / 2;
                        break;
                }
            }
            // 设置玩家位置
            player.setX(spawnX);
            player.setY(spawnY);

            //newRoom.setHasBeenPassed(true);
        }

        //生成敌人和道具
        if(!currentRoom.isHasBeenPassed())
        {
            currentRoom.spawnEnemies(entityManager);
            currentRoom.setHasBeenPassed(true);

            currentRoom.setupTools();
            entityManager.updateAdd();
        }

        System.out.println("进入房间 " + newRoom.getRoomNumber() + "，类型：" + newRoom.getType());
    }
    public void goToNextFloor(){
        //保存玩家当前状态
        Player savedPlayer = entityManager.getPlayer();
        int savedHealth = savedPlayer.getHealth();
        double savedDamage = savedPlayer.getDamage();
        double savedSpeed = savedPlayer.getSpeed();
        double savedFireRate = savedPlayer.getFireRate();
        double savedTearRange = savedPlayer.getTearRange();
        double savedTearSpeed = savedPlayer.getTearSpeed();
        boolean savedArrow = savedPlayer.isGetArrow();
        boolean savedOuijaBoard = savedPlayer.isGetOuijaBoard();
        boolean savedTranscendence = savedPlayer.isGetTranscendence();
        boolean savedPiggyBank = savedPlayer.isGetPiggyBank();
        boolean savedCallus = savedPlayer.isGetCallus();
        double savedWidth = savedPlayer.getWidth();
        double savedHeight = savedPlayer.getHeight();
        int savedCoins = savedPlayer.getCoins();

        int maxRedHearts = player.getMaxRedHearts();
        int redHearts = player.getRedHearts();
        int RedHeartPiece = player.getRedHeartPieces();

        //清理当前楼层资源
        entityManager.clearAll(); // 清除所有实体
        stopRoomMusic(); // 停止当前楼层音乐

        //生成下一层地图
        currentFloor++;
        mapGenerator.clearMap(); // 清除当前地图
        allRooms = mapGenerator.generateMap(currentFloor); // 生成新楼层地图
        currentRoom = mapGenerator.getStartRoom(); // 设置新楼层起始房间

        // 重新创建玩家并恢复状态
        double startX = ((currentRoom.getLeftWall() + currentRoom.getRightWall()) / 2.0) - (savedWidth / 2.0);
        double startY = ((currentRoom.getTopWall() + currentRoom.getBottomWall()) / 2.0) - (savedHeight / 2.0);

        player = new Player(startX, startY);
        player.setGameController(this);

        // 恢复玩家状态
        player.setHealth(savedHealth);
        player.setDamage(savedDamage);
        player.setSpeed(savedSpeed);
        player.setFireRate(savedFireRate);
        player.setTearRange(savedTearRange);
        player.setTearSpeed(savedTearSpeed);
        player.setMaxRedHearts(maxRedHearts);
        player.setRedHearts(redHearts);
        player.setRedHeartPieces(RedHeartPiece);
        player.setCoins(savedCoins);
        if (savedArrow) player.setGetArrow(true);
        if (savedOuijaBoard) player.setGetOuijaBoard(true);
        if (savedTranscendence) player.setGetTranscendence(true);
        if (savedPiggyBank) player.setGetPiggyBank(true);
        if (savedCallus) player.setGetCallus(true);

        entityManager.addEntity(player);

        //更新ui
        updateHUD();

        //播放新楼层音乐
        playRoomMusic();

        System.out.println("进入下一层: " + currentFloor);
    }
    private void renderMiniMap() {

        //Image minimap_icons = resLoader.loadImage("ui/minimap_icons.png"); //ui精灵图

        // 计算小地图位置
        int mapX = (int)(gameCanvas.getWidth() - MINI_MAP_SIZE - MAP_MARGIN);
        int mapY = MAP_MARGIN;

        // 绘制地图背景
        gc.setFill(new Color(0, 0, 0, 0.7));  // 半透明黑色背景
        gc.fillRect(mapX, mapY, MINI_MAP_SIZE, MINI_MAP_SIZE);
        gc.setStroke(Color.WHITE);
        gc.strokeRect(mapX, mapY, MINI_MAP_SIZE, MINI_MAP_SIZE);  // 边框

        // 计算地图中心偏移量
        int centerOffsetX = MINI_MAP_SIZE / 2 - ROOM_CELL_SIZE*2;
        int centerOffsetY = MINI_MAP_SIZE / 2;

        // 绘制所有房间
        for (Room room : allRooms) {
            Point roomPos = room.getPos();
            if (roomPos == null) continue;

            // 计算房间在小地图上的位置
            int drawX = mapX + centerOffsetX + (int)(roomPos.x * ROOM_CELL_SIZE*1.4) - ROOM_CELL_SIZE/2 ;
            int drawY = mapY + centerOffsetY + (int)(roomPos.y * ROOM_CELL_SIZE*1.4) - ROOM_CELL_SIZE/2 ;

            // 已探索的房间、当前房间和与当前房间连接的房间
            if (room.isHasBeenPassed() || room == currentRoom || MapGenerator.areRoomsConnected(currentRoom,room) || room.hasBeenSeen) {

                room.hasBeenSeen = true;

                // 根据房间类型设置
                if (room == currentRoom) {
                    gc.setFill(Color.YELLOW);  // 当前房间
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                    gc.drawImage(resLoader.loadImage("ui/minimap_icons/now.png"),
                            drawX,drawY,ROOM_CELL_SIZE,ROOM_CELL_SIZE);
                } else if (room.getType() == Room.RoomType.BOSS) {
                    gc.setFill(Color.RED);
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                    gc.drawImage(resLoader.loadImage("ui/minimap_icons/boss.png"),
                                drawX,drawY,ROOM_CELL_SIZE,ROOM_CELL_SIZE);  // BOSS房间
                } else if (room.getType() == Room.RoomType.TREASURE) {
                    gc.setFill(Color.GREEN);
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                    gc.drawImage(resLoader.loadImage("ui/minimap_icons/treasure.png"),
                            drawX,drawY,ROOM_CELL_SIZE,ROOM_CELL_SIZE);  // 道具房
                } else if (room.getType() == Room.RoomType.SHOP) {
                    gc.setFill(Color.BROWN);
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                    gc.drawImage(resLoader.loadImage("ui/minimap_icons/shop.png"),
                            drawX,drawY,ROOM_CELL_SIZE,ROOM_CELL_SIZE); // 商店
                } else if (room.getType() == Room.RoomType.SECRET) {
                    gc.setFill(Color.GRAY);
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                    gc.drawImage(resLoader.loadImage("ui/minimap_icons/secret.png"),
                            drawX,drawY,ROOM_CELL_SIZE,ROOM_CELL_SIZE);   // 隐藏房间
                } else if (room.getType() == Room.RoomType.EMPTY) {
                    gc.setFill(Color.WHITE);  // 空房间白色
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                } else {
                    gc.setFill(Color.ORANGE);   // 普通房间橙色
                    gc.fillRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
                }

                // 绘制房间边框
                gc.setStroke(Color.BLACK);
                gc.strokeRect(drawX, drawY, ROOM_CELL_SIZE, ROOM_CELL_SIZE);
            }
        }

        // 绘制房间之间的连接
        gc.setStroke(Color.LIGHTGRAY);
        for (Room room : allRooms) {
            if (!room.hasBeenSeen && room != currentRoom) continue;

            Point roomPos = room.getPos();
            if (roomPos == null) continue;

            // 检查各个方向的连接
            for (Door door : room.getDoors()) {

                Direction dir = door.getPosition();
                Point adjacentPos = roomPos.getAdjacent(dir);
                Room adjacentRoom = mapGenerator.roomGrid.get(adjacentPos);

                if (adjacentRoom != null && adjacentRoom.hasBeenSeen) {
                    int fromX = mapX + centerOffsetX + (int)(roomPos.x * ROOM_CELL_SIZE*1.4);
                    int fromY = mapY + centerOffsetY + (int)(roomPos.y * ROOM_CELL_SIZE*1.4);
                    int toX = mapX + centerOffsetX + (int)(adjacentPos.x * ROOM_CELL_SIZE*1.4);
                    int toY = mapY + centerOffsetY + (int)(adjacentPos.y * ROOM_CELL_SIZE*1.4);
                    if(dir == Direction.RIGHT) {
                        fromX = fromX + ROOM_CELL_SIZE/2;
                        toX = toX - ROOM_CELL_SIZE/2;
                    }else if(dir == Direction.LEFT) {
                        fromX = fromX - ROOM_CELL_SIZE/2;
                        toX = toX + ROOM_CELL_SIZE/2;
                    }else if(dir == Direction.TOP){
                        fromY = fromY - ROOM_CELL_SIZE/2;
                        toY = toY + ROOM_CELL_SIZE/2;
                    }else if(dir == Direction.BOTTOM){
                        fromY = fromY + ROOM_CELL_SIZE/2;
                        toY = toY - ROOM_CELL_SIZE/2;
                    }

                    gc.setLineWidth(3);
                    gc.strokeLine(fromX, fromY, toX, toY);
                }
            }
        }
    }
    //检测玩家是否接触出口
    private boolean checkTouchRapdoor(int x,int y,int width,int height){
        return x < player.getX() + player.getWidth() &&
                x + width > player.getX() &&
                y < player.getY() + player.getHeight() &&
                y + height > player.getY();
    }

    // 播放房间背景音乐
    private void playRoomMusic() {
        try {
            // 如果音乐已经在播放，先停止
            if (roomMusicPlayer != null && isMusicPlaying) {
                return; // 音乐已经在播放
            }

            // 如果播放器不存在，创建新的
            if (roomMusicPlayer == null) {
                URL musicUrl = getClass().getResource("/sounds/room.mp3");
                if (musicUrl != null) {
                    //System.out.println("成功找到房间背景音乐文件: " + musicUrl.toExternalForm());
                    Media roomMusic = new Media(musicUrl.toExternalForm());
                    roomMusicPlayer = new MediaPlayer(roomMusic);

                    // 设置音量
                    roomMusicPlayer.setVolume(musicVolume);

                    // 设置循环播放
                    roomMusicPlayer.setOnEndOfMedia(() -> {
                        //System.out.println("房间背景音乐播放完毕，重新开始播放");
                        roomMusicPlayer.seek(Duration.ZERO);
                        roomMusicPlayer.play();
                    });

                    // 添加状态变化监听
                    roomMusicPlayer.statusProperty().addListener((observable, oldStatus, newStatus) -> {
                        //System.out.println("房间背景音乐状态变化: " + oldStatus + " -> " + newStatus);
                        isMusicPlaying = (newStatus == MediaPlayer.Status.PLAYING);
                    });

                    // 添加错误监听
                    roomMusicPlayer.setOnError(() -> {
                        System.err.println("房间背景音乐播放错误：" + roomMusicPlayer.getError().getMessage());
                    });
                } else {
                    System.err.println("找不到房间背景音乐文件: /sounds/room.mp3");
                }
            }

            // 播放音乐
            if (roomMusicPlayer != null && !isMusicPlaying) {
                roomMusicPlayer.play();
                isMusicPlaying = true;
                //System.out.println("开始播放房间背景音乐");
            }
        } catch (Exception e) {
            System.err.println("播放房间背景音乐失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 停止房间背景音乐
    private void stopRoomMusic() {
        if (roomMusicPlayer != null && isMusicPlaying) {
            roomMusicPlayer.pause();
            isMusicPlaying = false;
            //System.out.println("房间背景音乐已暂停");
        }
    }

    // 新增播放死亡音效的方法
    private void playDeathSound() {
        try {
            // 如果死亡音效播放器不存在，创建新的
            if (deathSoundPlayer == null) {
                URL soundUrl = getClass().getResource("/sounds/dead.mp3");
                if (soundUrl != null) {
                    //System.out.println("成功找到死亡音效文件: " + soundUrl.toExternalForm());
                    Media deathSound = new Media(soundUrl.toExternalForm());
                    deathSoundPlayer = new MediaPlayer(deathSound);

                    // 设置音量
                    deathSoundPlayer.setVolume(musicVolume);

                    // 添加错误监听
                    deathSoundPlayer.setOnError(() -> {
                        System.err.println("死亡音效播放错误：" + deathSoundPlayer.getError().getMessage());
                    });
                } else {
                    System.err.println("找不到死亡音效文件: /sounds/dead.mp3");
                    return;
                }
            } else {
                // 如果已有播放器，将其重置到开始位置
                deathSoundPlayer.seek(Duration.ZERO);
            }

            // 播放死亡音效
            deathSoundPlayer.play();
            //System.out.println("播放死亡音效");
        } catch (Exception e) {
            System.err.println("播放死亡音效失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    // 新增播放受伤音效的方法
    public void playHurtSound() {
        try {
            // 如果受伤音效播放器不存在，创建新的
            if (hurtSoundPlayer == null) {
                URL soundUrl = getClass().getResource("/sounds/hurt0.mp3");
                if (soundUrl != null) {
                    //System.out.println("成功找到受伤音效文件: " + soundUrl.toExternalForm());
                    Media hurtSound = new Media(soundUrl.toExternalForm());
                    hurtSoundPlayer = new MediaPlayer(hurtSound);

                    // 设置音量
                    hurtSoundPlayer.setVolume(musicVolume);

                    // 添加错误监听
                    hurtSoundPlayer.setOnError(() -> {
                        System.err.println("受伤音效播放错误：" + hurtSoundPlayer.getError().getMessage());
                    });
                } else {
                    System.err.println("找不到受伤音效文件: /sounds/hurt0.mp3");
                    return;
                }
            } else {
                // 如果已有播放器，将其重置到开始位置
                hurtSoundPlayer.seek(Duration.ZERO);
            }

            // 播放受伤音效
            hurtSoundPlayer.play();
            //System.out.println("播放受伤音效");
        } catch (Exception e) {
            System.err.println("播放受伤音效失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void shootBreakSound(){
        try{
            //如果不存在，创建新的
            if (shootBreakSoundPlayer == null) {
                URL soundUrl = getClass().getResource("/sounds/shootBreak.mp3");
                if (soundUrl != null) {
                    //System.out.println("成功找到射击音效文件: " + soundUrl.toExternalForm());
                    Media shootBreakSound = new Media(soundUrl.toExternalForm());
                    shootBreakSoundPlayer = new MediaPlayer(shootBreakSound);

                    // 设置音量
                    shootBreakSoundPlayer.setVolume(musicVolume);

                    // 添加错误监听
                    shootBreakSoundPlayer.setOnError(() -> {
                        System.err.println("射击音效播放错误：" + shootBreakSoundPlayer.getError().getMessage());
                    });
                } else {
                    System.err.println("找不到射击音效文件: /sounds/shootBreak.mp3");
                    return;
                }
            } else {
                // 如果已有播放器，将其重置到开始位置
                shootBreakSoundPlayer.seek(Duration.ZERO);
            }
            // 播放射击音效
            shootBreakSoundPlayer.play();
            //System.out.println("播放击中敌人音效");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 新增播放射击音效的方法
    public void playShootSound() {
        try {
            // 如果射击音效播放器不存在，创建新的
            if (shootSoundPlayer == null) {
                URL soundUrl = getClass().getResource("/sounds/shoot.mp3");
                if (soundUrl != null) {
                    //System.out.println("成功找到射击音效文件: " + soundUrl.toExternalForm());
                    Media shootSound = new Media(soundUrl.toExternalForm());
                    shootSoundPlayer = new MediaPlayer(shootSound);

                    // 设置音量
                    shootSoundPlayer.setVolume(musicVolume);

                    // 添加错误监听
                    shootSoundPlayer.setOnError(() -> {
                        System.err.println("射击音效播放错误：" + shootSoundPlayer.getError().getMessage());
                    });
                } else {
                    System.err.println("找不到射击音效文件: /sounds/shoot.mp3");
                    return;
                }
            } else {
                // 如果已有播放器，将其重置到开始位置
                shootSoundPlayer.seek(Duration.ZERO);
            }

            // 播放射击音效
            shootSoundPlayer.play();
            //System.out.println("播放射击音效");
        } catch (Exception e) {
            System.err.println("播放射击音效失败: " + e.getMessage());
            e.printStackTrace();
        }
    }



    // 初始化死亡图像视图
    private void initTestamentView() {
        try {
            // 创建死亡图像视图
            testamentImageView = new ImageView();
            Image testamentImage = new Image(getClass().getResourceAsStream("/images/panel/testament_back.png"));
            testamentImageView.setImage(testamentImage);
            
            // 设置图像视图的属性
            testamentImageView.setPreserveRatio(true);
            testamentImageView.setSmooth(true); // 图像平滑渲染
            testamentImageView.setOpacity(0.0); // 初始为透明
            testamentImageView.setVisible(false);
            
            // 创建一个StackPane作为图像的容器，确保居中
            StackPane imageContainer = new StackPane();
            imageContainer.setAlignment(javafx.geometry.Pos.CENTER);
            imageContainer.getChildren().add(testamentImageView);
            
            // 将图像容器添加到面板
            gamePane.getChildren().add(imageContainer);
            
            // 对于AnchorPane，使用约束确保容器铺满整个面板
            AnchorPane.setTopAnchor(imageContainer, 0.0);
            AnchorPane.setBottomAnchor(imageContainer, 0.0);
            AnchorPane.setLeftAnchor(imageContainer, 0.0);
            AnchorPane.setRightAnchor(imageContainer, 0.0);
            
            // 添加宽度和高度属性绑定，确保图像始终与游戏画布大小一致
            testamentImageView.fitWidthProperty().bind(gameCanvas.widthProperty());
            testamentImageView.fitHeightProperty().bind(gameCanvas.heightProperty());
        } catch (Exception e) {
            System.err.println("加载死亡图像失败: " + e.getMessage());
        }
    }
    
    // 显示死亡图像并播放淡入动画
    private void showTestamentImage() {
        if (testamentImageView != null) {
            Platform.runLater(() -> {
                testamentImageView.setVisible(true);
                testamentVisible = true;
                
                // 创建淡入动画
                FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), testamentImageView);
                fadeTransition.setFromValue(0.0);
                fadeTransition.setToValue(1.0);
                fadeTransition.play();
                
                // 确保游戏窗口获得焦点
                if (stage != null) {
                    stage.requestFocus();
                }
                
                // 显示提示信息
                System.out.println("游戏结束！按空格键返回开始界面，或按R键重新开始游戏。");
            });
        }
    }

    public void playGetPropSound(){
        try{
            //如果不存在，创建新的
            if (getPropSoundPlayer == null) {
                URL soundUrl = getClass().getResource("/sounds/getProp.mp3");
                if (soundUrl != null) {
                    Media getPropSound = new Media(soundUrl.toExternalForm());
                    getPropSoundPlayer = new MediaPlayer(getPropSound);

                    // 设置音量
                    getPropSoundPlayer.setVolume(musicVolume);

                    // 添加错误监听
                    getPropSoundPlayer.setOnError(() -> {
                        System.err.println("获取道具音效播放错误：" + getPropSoundPlayer.getError().getMessage());
                    });
                } else {
                    System.err.println("找不到获取道具音效文件: /sounds/getProp.mp3");
                    return;
                }
            } else {
                // 如果已有播放器，将其重置到开始位置
                getPropSoundPlayer.seek(Duration.ZERO);
            }
            // 播放获取道具音效
            getPropSoundPlayer.play();
        }catch(Exception e){
            System.err.println("播放获取道具音效失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // 清理资源
    public void cleanup() {
        // 停止游戏循环
        isRunning = false;
        
        // 释放音频资源
        if (roomMusicPlayer != null) {
            roomMusicPlayer.stop();
            roomMusicPlayer.dispose();
            roomMusicPlayer = null;
        }
        if (deathSoundPlayer != null) {
            deathSoundPlayer.stop();
            deathSoundPlayer.dispose();
            deathSoundPlayer = null;
        }
        if (hurtSoundPlayer != null) {
            hurtSoundPlayer.stop();
            hurtSoundPlayer.dispose();
            hurtSoundPlayer = null;
        }
        if (shootSoundPlayer != null) {
            shootSoundPlayer.stop();
            shootSoundPlayer.dispose();
            shootSoundPlayer = null;
        }
        if (shootBreakSoundPlayer != null) {
            shootBreakSoundPlayer.stop();
            shootBreakSoundPlayer.dispose();
            shootBreakSoundPlayer = null;
        }

        if (getPropSoundPlayer != null) {
            getPropSoundPlayer.stop();
            getPropSoundPlayer.dispose();
            getPropSoundPlayer = null;
        }
    }

    public AnchorPane getGamePane() {
        return gamePane;
    }

    public void setGamePane(AnchorPane gamePane) {
        this.gamePane = gamePane;
    }
}