package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class Tool extends Entity {
    public static  Map<ToolType, Image> toolTypeMap = new ConcurrentHashMap<>(){{
        put(ToolType.ARROW,ResLoader.getInstance().loadImage( "prop/arrow.png"));
        put(ToolType.MILK,ResLoader.getInstance().loadImage( "prop/milk.png"));
        put(ToolType.STEVEN,ResLoader.getInstance().loadImage( "prop/steven.png"));
        put(ToolType.SAD_ONION,ResLoader.getInstance().loadImage( "prop/sad_onion.png"));
        put(ToolType.TRANSCENDENCE,ResLoader.getInstance().loadImage( "prop/transcendence.png"));
        put(ToolType.OUIJA_BOARD,ResLoader.getInstance().loadImage( "prop/ouija_board.png"));
        put(ToolType.HEART_ONE,ResLoader.getInstance().loadImage( "prop/heart_one.png"));
        put(ToolType.HEART_TWO,ResLoader.getInstance().loadImage( "prop/heart_two.png"));
        put(ToolType.HEART_HALF,ResLoader.getInstance().loadImage( "prop/heart_half.png"));
        put(ToolType.COIN,ResLoader.getInstance().loadImage( "prop/coin.png"));
        put(ToolType.COIN_DOUBLE,ResLoader.getInstance().loadImage( "prop/coin_double.png"));
        put(ToolType.GOAT_HOOF,ResLoader.getInstance().loadImage( "prop/goat_hoof.png"));
        put(ToolType.PIGGY_BANK,ResLoader.getInstance().loadImage( "prop/piggy_bank.png"));
        put(ToolType.MAGIC_MUSHROOM,ResLoader.getInstance().loadImage( "prop/magic_mushroom.png"));
        put(ToolType.CALLUS,ResLoader.getInstance().loadImage( "prop/callus.png"));
        put(ToolType.WHIP_WORM,ResLoader.getInstance().loadImage( "prop/whip_worm.png"));
    }};
    public static  Map<ToolType, String> toolNameMap = new ConcurrentHashMap<>(){{
        put(ToolType.ARROW,"丘比特之箭—子弹穿透");
        put(ToolType.MILK,"牛奶—血量上限UP");
        put(ToolType.STEVEN,"史蒂文—伤害增加");
        put(ToolType.SAD_ONION,"伤心洋葱—射速增加");
        put(ToolType.TRANSCENDENCE,"超凡升天—越过障碍物");
        put(ToolType.OUIJA_BOARD,"通灵版—子弹透明");
        put(ToolType.HEART_ONE,"一颗红心");
        put(ToolType.HEART_TWO,"两颗红心");
        put(ToolType.HEART_HALF,"半颗红心");
        put(ToolType.COIN,"一枚金币");
        put(ToolType.COIN_DOUBLE,"两枚金币");
        put(ToolType.GOAT_HOOF,"山羊蹄子—速度提升");
        put(ToolType.PIGGY_BANK,"小猪银行—好多钱!");
        put(ToolType.MAGIC_MUSHROOM,"魔法蘑菇—射程提升");
        put(ToolType.CALLUS,"老茧—无视障碍物伤害");
        put(ToolType.WHIP_WORM,"鞭状蠕虫—子弹速度增加");
    }};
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
        COIN_DOUBLE(2),
        GOAT_HOOF(0.2), //山羊蹄子:速度提升
        PIGGY_BANK, //小猪银行,金币+3，受伤有概率获得金币,仅在隐藏房生成
        MAGIC_MUSHROOM(60), //魔法蘑菇,射程增加
        CALLUS, //老茧: 无视障碍物伤害
        WHIP_WORM(0.5); //鞭状蠕虫: 子弹速度增加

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
    private Image  uiImage = ResLoader.getInstance().loadImage("panel/prop_name.png");
    public boolean shouldDrawUI = false;
    public boolean coinNotEnough = false;
    public int dur = 80; //UI绘制时间
    public Font ttfFont = loadCustomFont("/fonts/方正流行体_GBK.TTF", 34); //字体


    public Tool(double x,double y){
        super(x,y,50,50);
        this.type = getRandomToolTypeForTreasure();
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
        this.image = toolTypeMap.get(type);
        if(type == ToolType.ARROW){
            this.width = 23;
            this.height = 55;
        }
    }

    public void update() {
        checkPlayerCollision();
    }

    // 检查与玩家的碰撞
    private void checkPlayerCollision() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player != null && player.isAlive() && player.collidesWithHitbox(this) && isAlive()) {
            if(!isInShop){
                applyEffect(player);
                setAlive(false); // 道具被拾取后消失
            }else{
                if(player.getCoins()>=3){
                    player.addCoin(-3);
                    applyEffect(player);
                    setAlive(false);
                }else{
                    coinNotEnough = true;
                }
            }
        }
    }

    // 应用道具效果
    private void applyEffect(Player player) {
        shouldDrawUI = true;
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
            case GOAT_HOOF:
                player.setSpeed(player.getSpeed()+type.value);
                System.out.println("山羊蹄子:速度提升");
                break;
            case PIGGY_BANK:
                player.addCoin(3);
                player.setGetPiggyBank(true);
                System.out.println("小猪银行,金币+3，受伤有概率获得金币");
                break;
            case MAGIC_MUSHROOM:
                player.setTearRange(player.getTearRange()+type.value);
                System.out.println("魔法蘑菇: 射程增加");
                break;
            case CALLUS:
                player.setGetCallus(true);
                System.out.println("老茧: 无视障碍物伤害");
                break;
            case WHIP_WORM:
                player.setTearSpeed(player.getTearSpeed()+type.value);
                System.out.println("鞭状蠕虫: 子弹速度增加");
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
    public void renderUI(GraphicsContext gc,double x, double y, double width, double height){
        if(shouldDrawUI){
            gc.drawImage(uiImage,x,y,width,height);
            //设置字体
            gc.setFont(ttfFont); // 应用自定义字体
            gc.setFill(Color.WHITE); // 设置文本颜色
            String text = toolNameMap.get(type);
            gc.fillText(text, x + width/2 - (34 * text.length()/2), y + height/2 + 5); // 填充文本
            dur--;
            if(dur < 0){
                shouldDrawUI = false;
                dur = 100;
            }
        }
    }
    public void renderText(GraphicsContext gc,double x, double y, double width, double height,String text,Color color){
            gc.drawImage(uiImage,x,y,width,height);
            gc.setFont(ttfFont); // 应用自定义字体
            gc.setFill(color); // 设置文本颜色
            gc.fillText(text, x + width/2 - (34 * text.length()/2), y + height/2 + 5); // 填充文本
    }
    public void renderCoinNotEnough(GraphicsContext gc,double x, double y, double width, double height){
        if(coinNotEnough){
            gc.drawImage(uiImage,x,y,width,height);
            gc.setFont(ttfFont); // 应用自定义字体
            gc.setFill(Color.RED); // 设置文本颜色
            String text = "没有足够的金币";
            gc.fillText(text, x + width/2 - (34 * text.length()/2), y + height/2 + 5); // 填充文本
            dur--;
            if(dur < 0){
                coinNotEnough = false;
                dur = 100;
            }
        }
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

    public static ToolType getRandomToolTypeForTreasure() {
        double random = rand.nextDouble();
        if(random < 0.2) {
            return ToolType.STEVEN;
        }
        else if(random < 0.3) {
            return ToolType.SAD_ONION;
        }
        else if(random < 0.4) {
            return ToolType.WHIP_WORM;
        }
        else if(random < 0.5) {
            return ToolType.MILK;
        }
        else if(random < 0.6) {
            return ToolType.ARROW;
        }
        else if(random < 0.7) {
            return ToolType.GOAT_HOOF;
        }
        else if(random < 0.8) {
            return ToolType.CALLUS;
        }
        else if(random < 0.9) {
            return ToolType.MAGIC_MUSHROOM;
        }
        else {
            return ToolType.OUIJA_BOARD;
        }
    }
    public static ToolType getRandomToolTypeForShop() {
        double random = rand.nextDouble();
        if(random < 0.2) {
            return ToolType.STEVEN;
        }
        else if(random < 0.3) {
            return ToolType.SAD_ONION;
        }
        else if(random < 0.4) {
            return ToolType.WHIP_WORM;
        }
        else if(random < 0.5) {
            return ToolType.HEART_ONE;
        }
        else if(random < 0.6) {
            return ToolType.ARROW;
        }
        else if(random < 0.7) {
            return ToolType.GOAT_HOOF;
        }
        else if(random < 0.8) {
            return ToolType.CALLUS;
        }
        else if(random < 0.9) {
            return ToolType.MAGIC_MUSHROOM;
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
    public static ToolType getRandomToolTypeForSecret() {
        double random = rand.nextDouble();
        if(random < 0.3) {
            return ToolType.PIGGY_BANK; //70%
        }else if(random < 0.6) {
            return ToolType.TRANSCENDENCE; //30%
        }else{
            return ToolType.PIGGY_BANK;
        }
    }
    public static Font loadCustomFont(String fontPath, double size) {
        try {
            Font font = Font.loadFont(Tool.class.getResourceAsStream(fontPath), size);
            return (font != null) ? font : Font.font(size);
        } catch (Exception e) {
            System.err.println("加载失败：" + e.getMessage());
            return Font.font(size);
        }
    }
}
