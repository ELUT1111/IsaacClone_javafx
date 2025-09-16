package com.example.isaacclone.entities;

import javafx.scene.canvas.GraphicsContext;
import com.example.isaacclone.input.InputHandler;
import com.example.isaacclone.rooms.Room;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class EntityManager {
    // 单例模式
    private static EntityManager instance;

    private List<Entity> entities;
    private List<Entity> toAdd; // 待添加的实体
    public static int randBoss = 0; //用于boss随机循环生成

    public EntityManager() {
        entities = new ArrayList<>();
        toAdd = new ArrayList<>();
        Random rand = new Random();
        randBoss = rand.nextInt(2);
    }

    // 获取单例实例
    public static EntityManager getInstance() {
        if (instance == null) {
            instance = new EntityManager();
        }
        return instance;
    }

    // 添加实体
    public void addEntity(Entity entity) {
        toAdd.add(entity);
    }

    // 更新所有实体
    public void update(double delta, InputHandler input, Room room) {
        // 添加待添加的实体
        entities.addAll(toAdd);
        toAdd.clear();

        // 更新所有实体
        for (Entity entity : new ArrayList<>(entities)) { // 使用副本避免ConcurrentModificationException
            if (entity!=null && entity.isAlive()) {//添加null判断
                entity.update(delta, input, room);
            } else if (entity!=null) {
                entities.remove(entity);
            }
        }
    }
    public void updateAdd() {
        // 添加待添加的实体
        entities.addAll(toAdd);
        toAdd.clear();
    }

    // 渲染所有实体
    public void render(GraphicsContext gc) {
        // 使用实体列表的副本避免ConcurrentModificationException
        for (Entity entity : new ArrayList<>(entities)) {
            if (entity != null && entity.isAlive()) {
                entity.render(gc);
            }
        }
    }

    // 获取玩家
    public Player getPlayer() {
        for (Entity entity : entities) {
            if (entity instanceof Player && entity.isAlive()) {
                return (Player) entity;
            }
        }
        return null;
    }

    // 获取所有敌人
    public List<Enemy> getEnemies() {
        // 使用实体列表的副本避免ConcurrentModificationException
        return new ArrayList<>(entities).stream()
                .filter(e -> e instanceof Enemy && e.isAlive())
                .map(e -> (Enemy) e)
                .collect(Collectors.toList());
    }

    // 清除所有实体
    public void clearAll() {
        for(Entity ent : entities){
            ent.setAlive(false);
            if(ent instanceof Enemy){
                ((Enemy) ent).cleanupAnimation();
            }
        }
        entities.clear();
        toAdd.clear();
    }

    //保留玩家的清除方法
    public void clearNonPlayerEntities() {
        for(Entity ent : entities){
            if(ent instanceof Enemy){
                ((Enemy) ent).cleanupAnimation();
            }
        }
        // 移除其他实体
        entities.removeIf(e -> !(e instanceof Player && e.isAlive()));
        // 清除待添加的非玩家实体
        toAdd.removeIf(e -> !(e instanceof Player && e.isAlive()));
    }

    public List<Entity> getEntities() {
        return new ArrayList<>(entities);
    }

}