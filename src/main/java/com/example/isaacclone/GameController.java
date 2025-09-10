package com.example.isaacclone;


import com.example.isaacclone.rooms.Door;
import com.example.isaacclone.rooms.MapGenerator;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import com.example.isaacclone.entities.EntityManager;
import com.example.isaacclone.entities.Player;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import com.example.isaacclone.rooms.RoomGenerator;
//新增import语句
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import java.util.List;
import java.util.Optional;

public class GameController {
    @FXML private AnchorPane gamePane;
    @FXML private Canvas gameCanvas;
    @FXML private Label healthLabel;
    @FXML private Label damageLabel;
    @FXML private Label speedLabel;
    @FXML private Label roomLabel;
    @FXML private Label enemiesLabel;

    private GraphicsContext gc;
    private static EntityManager entityManager;
    private InputHandler inputHandler;
    private static Room currentRoom;
    private boolean isRunning;
    private Player player;
    private boolean isGameOver = false;
    private MapGenerator mapGenerator;
    private List<Room> allRooms;
    // 添加以下成员变量
    private Stage pauseStage;
    private boolean isPaused = false;

    @FXML
    public void initialize() {
        // 初始化画布
        gc = gameCanvas.getGraphicsContext2D();

        // 初始化游戏组件
        inputHandler = new InputHandler();
        entityManager = EntityManager.getInstance();
        currentRoom = RoomGenerator.generateRandomRoom();
        mapGenerator = new MapGenerator();

        // 创建玩家,确报玩家在中心

        // 1. 先定义好玩家的尺寸（要和你 Player 构造函数里 super() 的尺寸一致）
        final double playerWidth = 28;
        final double playerHeight = 33;

        // 2. 计算出能让玩家视觉居中的左上角坐标
        double startX = ((currentRoom.getLeftWall() + currentRoom.getRightWall()) / 2.0) - (playerWidth / 2.0);
        double startY = ((currentRoom.getTopWall() + currentRoom.getBottomWall()) / 2.0) - (playerHeight / 2.0);

        // 3. 在这个计算好的坐标上创建玩家
        player = new Player(startX, startY);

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
            gamePane.requestFocus();
            System.out.println("面板已获取焦点");
        });
    }

    private void setupInputHandling() {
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

                // 更新游戏逻辑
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

            // 检查玩家是否死亡
            if (player != null && !player.isAlive()) {
                isGameOver = true;
            }

            // 检查房间是否清空
            if (currentRoom.isCleared(entityManager)) {
                // 房间清空逻辑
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
        }

        // 更新UI信息
        updateHUD();
    }

    private void render() {
        // 清空画布
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, gameCanvas.getWidth(), gameCanvas.getHeight());

        // 渲染房间
        currentRoom.render(gc);

        // 渲染所有实体
        entityManager.render(gc);
    }

    private void updateHUD() {

        // 使用Platform.runLater()将UI操作提交到FX应用线程
        Platform.runLater(() -> {
            // 更新玩家状态显示
            healthLabel.setText("生命值: " + player.getHealth());
            damageLabel.setText("伤害: " + player.getDamage());
            speedLabel.setText("速度: " + player.getSpeed());

            // 更新房间信息
            roomLabel.setText("房间: " + currentRoom.getRoomNumber());
            enemiesLabel.setText("敌人: " + currentRoom.getRemainingEnemies(entityManager) +
                    "/" + currentRoom.getTotalEnemies());
        });
    }

    // 修改handleKeyPress方法，添加ESC键处理
    private void handleKeyPress(KeyEvent event) {
        inputHandler.handleKeyPress(event);

//        if (event.getCode().equals(inputHandler.getKeyMap().get(InputHandler.Key.NEXT_ROOM))) {
//            System.out.println("尝试进入下一房间");
//            toggleRoom();
//        }
//        // 处理房间切换
//        if (event.getCode().equals(inputHandler.getKeyMap().get(InputHandler.Key.NEXT_ROOM))) {
//            System.out.println("尝试进入下一房间");
//            if (currentRoom.isCleared(entityManager)) {
//                // 找到下一个房间（实际应根据门的位置和玩家位置判断）
//                Optional<Room> nextRoom = findNextRoom(currentRoom);
//                nextRoom.ifPresent(room -> {
//                    currentRoom = room;
//                    // 重置实体管理器并生成新房间的敌人
//                    entityManager.clearAll();
//                    entityManager.addEntity(player);
//                    currentRoom.spawnEnemies(entityManager);
//                    // 重置玩家位置到房间中心
//                    player.setX(300);
//                    player.setY(250);
//
//                    System.out.println("当前房间: "+currentRoom.getType()+"\n坐标: "+currentRoom.getPos());
//
//                });
//            }
//        }

        // 处理暂停键（ESC）
        if (event.getCode().equals(inputHandler.getKeyMap().get(InputHandler.Key.PAUSE)) && !isGameOver) {
            if (!isPaused) {
                pauseGame();
            }
        }
    }

    // 添加暂停游戏方法
    private void pauseGame() {
        isPaused = true;
        try {
            // 加载暂停界面
            FXMLLoader fxmlLoader = new FXMLLoader(IsaacGame.class.getResource("pause-menu.fxml"));
            Scene pauseScene = new Scene(fxmlLoader.load(), 400, 300);

            pauseStage = new Stage();
            pauseStage.setTitle("游戏暂停");
            pauseStage.setScene(pauseScene);
            pauseStage.initOwner(gamePane.getScene().getWindow());
            pauseStage.setResizable(false);

            // 设置控制器引用
            PauseMenuController controller = fxmlLoader.getController();
            controller.setPauseStage(pauseStage);
            controller.setGameController(this);

            pauseStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 添加继续游戏方法
    public void resumeGame() {
        isPaused = false;
        gamePane.requestFocus(); // 重新获取焦点以接收输入
    }

    // 添加退出游戏方法
    public void exitGame() {
        Platform.exit();
        System.exit(0);
    }


    private void handleKeyRelease(KeyEvent event) {
        inputHandler.handleKeyRelease(event);
    }

    private void resetGame() {
        // 重置游戏状态
        isGameOver = false;

        // 重置房间编号
        RoomGenerator.resetRoomNumbering();

        // 清空所有实体
        entityManager.clearAll();

        // 生成新房间
        mapGenerator.clearMap();
        allRooms = mapGenerator.generateMap(1); // 生成第一层地图
        currentRoom = mapGenerator.getStartRoom(); // 设置起始房间

        // 创建新玩家
        player = new Player(300, 250);
        entityManager.addEntity(player);

        // 生成新房间的敌人
        //currentRoom.spawnEnemies(entityManager);
    }

//    // 查找下一个房间  备用
//    private Optional<Room> findNextRoom(Room current) {
//        int currentIndex = allRooms.indexOf(current);
//        if (currentIndex + 1 < allRooms.size()) {
//            return Optional.of(allRooms.get(currentIndex + 1));
//        }
//        return Optional.empty();
//    }

    //进入房间
    public static void enterRoom(Room newRoom, Door comingDoor) {
        // 清除旧房间的敌人和子弹
        entityManager.clearNonPlayerEntities();

        // 更新当前房间引用
        currentRoom = newRoom;

// 设置玩家位置
        Player player = entityManager.getPlayer();
        if (player != null) {
            double spawnX, spawnY;
            int doorOffset = 20; // 玩家与门的距离偏移量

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
        }

        //生成敌人
//        if(!currentRoom.))
//        {
//            currentRoom.spawnEnemies(entityManager);
//        }
        if(!currentRoom.isHasBeenPassed())
        {
            currentRoom.spawnEnemies(entityManager);
            currentRoom.setHasBeenPassed(true);
        }


        System.out.println("进入房间 " + newRoom.getRoomNumber() + "，类型：" + newRoom.getType());
    }
}
