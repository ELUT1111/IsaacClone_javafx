package com.example.isaacclone.entities;

import com.example.isaacclone.GameController;
import com.example.isaacclone.ResLoader;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import javafx.scene.canvas.GraphicsContext;

import java.util.List;
import java.util.Random;

public class Obstacle extends Entity {
    //Obstacle为不移动的实体，不必在实体管理器中管理
    public enum ObstacleType {
        STONE,
        ROCK,
        MUSHROOM,
        SPINE,
        SPINE_ROCK
    }
    int damage;
    ObstacleType type;
    public static Random rand = new Random();

    public Obstacle(double x, double y, double width, double height, ObstacleType type, int damage) {
        super(x, y, width, height);
        this.x = x;
        this.y = y;
        this.damage = damage;
        this.type = type;
        this.speed  = 0;
    }

    public void update() {
        // 检查碰撞
        checkPlayerCollision();

        checkBulletCollision();

        checkEnemyCOllision();
    }

    @Override
    public void update(double delta, InputHandler input, Room room) {
        return;
    }

    @Override
    public void render(GraphicsContext gc) {
        if(getType() == Obstacle.ObstacleType.STONE){
            gc.drawImage(ResLoader.getInstance().loadImage("obstacle/stone.png"), getX(), getY(), getWidth(), getWidth());
        }else if(getType() == Obstacle.ObstacleType.SPINE){
            gc.drawImage(ResLoader.getInstance().loadImage("obstacle/spine.png"), getX(), getY(), getWidth(), getWidth());
        }else if(getType() == ObstacleType.ROCK){
            gc.drawImage(ResLoader.getInstance().loadImage("obstacle/rock.png"), getX(), getY(), getWidth(), getWidth());
        } else if(getType() == ObstacleType.MUSHROOM){
            gc.drawImage(ResLoader.getInstance().loadImage("obstacle/mushroom.png"), getX(), getY(), getWidth(), getWidth());
        } else if(getType() == ObstacleType.SPINE_ROCK){
            gc.drawImage(ResLoader.getInstance().loadImage("obstacle/spine_rock.png"), getX(), getY(), getWidth(), getWidth());
        }
    }
    private void checkPlayerCollision() {
        Player player = EntityManager.getInstance().getPlayer();
        if (player != null && player.collidesWithHitbox(this) && player.isAlive() && !player.isGetTranscendence()) {
            if(this.type == ObstacleType.SPINE || this.type == ObstacleType.SPINE_ROCK) {
                if(!player.isGetCallus()){
                    player.takeDamage(damage);
                }
            }
            if(this.type == ObstacleType.STONE || this.type == ObstacleType.ROCK || this.type == ObstacleType.MUSHROOM || this.type == ObstacleType.SPINE_ROCK) {
                resolveCollision(player);
            }
        }
    }

    private void checkBulletCollision() {
        Player player = EntityManager.getInstance().getPlayer();{
            List<Entity> entities = EntityManager.getInstance().getEntities();
            for (Entity entity : entities) {
                if (entity instanceof Bullet && entity.isAlive() && collidesWith(entity)) {
                    if (this.type == ObstacleType.STONE || this.type == ObstacleType.MUSHROOM || this.type == ObstacleType.SPINE_ROCK || this.type == ObstacleType.ROCK) {
                        if((player!=null&& player.isAlive() && !player.isGetOuijaBoard()) || ((Bullet) entity).shooter instanceof BossEnemy){
                            entity.setAlive(false); // 销毁子弹
                        }
                    }
                }
            }
        }
    }

    private void checkEnemyCOllision(){
        List<Entity> entities = EntityManager.getInstance().getEntities();
        for (Entity entity : entities) {
            if (entity instanceof Enemy && entity.isAlive() && collidesWith(entity)) {
                if (this.type == ObstacleType.STONE || this.type == ObstacleType.ROCK || this.type == ObstacleType.SPINE_ROCK || this.type == ObstacleType.MUSHROOM) {
                    resolveCollision(entity);
                }
            }
        }
    }

    public void resolveCollision(Entity other) {
        // 计算水平和垂直方向的重叠量
        double overlapX = Math.min(x + width, other.x + other.width) - Math.max(x, other.x);
        double overlapY = Math.min(y + height, other.y + other.height) - Math.max(y, other.y);

        // 判断碰撞方向并重置碰撞者位置
        if (overlapX < overlapY) {
            // 水平方向碰撞
            if (other.x < x) {
                other.setX(x - other.width);
            } else {
                other.setX(x + width);
            }
        } else {
            // 垂直方向碰撞
            if (other.y < y) {
                other.setY(y - other.height);
            } else {
                other.setY(y + height);
            }
        }
    }

    public static ObstacleType getRandomObstacleType() {
        return ObstacleType.values()[rand.nextInt(ObstacleType.values().length)];
    }

    public ObstacleType getType() {
        return type;
    }
}

