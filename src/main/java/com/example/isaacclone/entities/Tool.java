package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

public class Tool extends Entity {
    public enum ToolType {
        ARROW, //丘比特之箭使子弹具有穿透效果
        MILK(1), //牛奶增加一格血量上限
        STEVEN(1), //史蒂夫:伤害+1
        SAD_ONION(5),//伤心洋葱:增加射速
        TRANSCENDENCE,//超凡升天:身体消失，能够无视障碍物,仅在隐藏房生成
        OUIJA_BOARD,//通灵版:使子弹能穿越障碍物
        HEART_ONE(2),//红心凋落物
        HEART_TWO(4),
        HEART_HALF(1),
        COIN(1),//金币
        COIN_DOUBLE(2);
        public final double value;

        ToolType(){
            this.value = 0;
        }
        ToolType(double value) {
            this.value = value;
        }
    }
    private ToolType type;
    private Image image = null;
    public static Random rand = new Random();
    public boolean isInShop = false;

    public Tool(double x,double y){
        super(x,y,50,50);
        this.type = getRandomToolType();
        if(type == ToolType.ARROW){
            width=23;
            height=55;
        }
        if(type == ToolType.HEART_HALF || type == ToolType.HEART_ONE || type == ToolType.HEART_TWO){
            width=30;
            height=30;
        }
    }

    public Tool(double x, double y, double width, double height, ToolType type) {
        super(x, y, width, height);
        this.type = type;
        this.alive = true;
        switch (type) {
            case ARROW:
                image = ResLoader.getInstance().loadImage( "prop/arrow.png");
                this.width = 23;
                this.height = 55;
                break;
            case MILK:
                image = ResLoader.getInstance().loadImage( "prop/milk.png");
                break;
            case STEVEN:
                image = ResLoader.getInstance().loadImage( "prop/steven.png");
                break;
            case SAD_ONION:
                image = ResLoader.getInstance().loadImage( "prop/sad_onion.png");
                break;
            case OUIJA_BOARD:
                image = ResLoader.getInstance().loadImage( "prop/ouija_board.png");
                break;
            case TRANSCENDENCE:
                image = ResLoader.getInstance().loadImage( "prop/transcendence.png");
                break;
            case HEART_ONE:
                image = ResLoader.getInstance().loadImage( "prop/heart_one.png");
                break;
            case HEART_TWO:
                image = ResLoader.getInstance().loadImage("prop/heart_two.png");
                break;
            case HEART_HALF:
                image = ResLoader.getInstance().loadImage("prop/heart_half.png");
                break;
            case COIN:
                image = ResLoader.getInstance().loadImage( "prop/coin.png");
                break;
            case COIN_DOUBLE:
                image = ResLoader.getInstance().loadImage( "prop/coin_double.png");
                break;
        }

    }

    public void update() {
        checkPlayerCollision();
    }

    // 检查与玩家的碰撞
    private void checkPlayerCollision() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player != null && player.isAlive() && collidesWith(player) && isAlive()) {
            if(!isInShop){
                applyEffect(player);
                setAlive(false); // 道具被拾取后消失
            }else{
                if(player.getCoins()>=2){
                    player.addCoin(-2);
                    applyEffect(player);
                    setAlive(false);
                }
            }
        }
    }

    // 应用道具效果
    private void applyEffect(Player player) {
        switch (type) {
            case ARROW:
                player.setGetArrow(true);
                System.out.println("丘比特之剑:子弹可穿透");
                break;
            // 在Tool类的applyEffect方法中
            case MILK:
                // 增加一个红心容器
                //player.setRedHearts(player.getRedHearts() + 1);
                player.setMaxRedHearts(player.getMaxRedHearts()+1);
                // 同时恢复一个整心
                player.heal(4);
                System.out.println("牛奶:增加一个红心容器并额外回复1颗心");
                break;
            case STEVEN:
                player.setDamage(player.getDamage() + (int)type.value);
                System.out.println("史蒂文: 基础伤害UP");
                break;
            case SAD_ONION:
                player.setFireRate(player.getFireRate() - (int)type.value);
                System.out.println("伤心洋葱: 射速增加");
                break;
            case OUIJA_BOARD:
                player.setGetOuijaBoard(true);
                System.out.println("通灵版: 子弹可穿过障碍物");
                break;
            case TRANSCENDENCE:
                player.setGetTranscendence(true);
                System.out.println("超凡升天: 现在可以跨越障碍物");
                break;
            case HEART_HALF:
                player.heal(1);
                break;
            case HEART_ONE:
                player.heal(2);
                break;
            case HEART_TWO:
                player.heal(4);
                break;
            case COIN:
                player.addCoin(1);
                break;
            case COIN_DOUBLE:
                player.addCoin(2);
                break;
        }

        //播放获得道具音效
        GameController gameController = player.getGameController();
        if(gameController != null){
            gameController.playGetPropSound();
        }
    }

    @Override //弃用
    public void update(double delta, InputHandler input, Room room) {

    }

    @Override
    public void render(GraphicsContext gc) {
        gc.drawImage(image, x, y, width, height);
    }

    public ToolType getType() {
        return type;
    }

    public void setType(ToolType type) {
        this.type = type;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public static ToolType getRandomToolType() {
        double random = rand.nextDouble();
        if(random < 0.3) {
            return ToolType.STEVEN;
        }
        else if(random < 0.6) {
            return ToolType.SAD_ONION;
        }
        else if(random < 0.7) {
            return ToolType.MILK;
        }
        else if(random < 0.85) {
            return ToolType.ARROW;
        }
        else {
            return ToolType.OUIJA_BOARD;
        }
    }

    public boolean isInShop() {
        return isInShop;
    }

    public void setInShop(boolean inShop) {
        isInShop = inShop;
    }

    public static ToolType getRandomToolTypeForCoins() {
        double random = rand.nextDouble();
        if(random < 0.3) {
            return ToolType.COIN;
        }else if(random < 0.6) {
            return ToolType.COIN_DOUBLE;
        }else{
            return ToolType.COIN;
        }

    }
}
