package com.example.isaacclone.rooms;

import java.util.*;
import java.util.stream.Collectors;
// 点坐标类，用于记录房间位置
public  class Point {
    public int x;
    public int y;

    Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // 计算相邻点
    public Point getAdjacent(Direction dir) {
        switch (dir) {
            case TOP: return new Point(x, y - 1);
            case BOTTOM: return new Point(x, y + 1);
            case LEFT: return new Point(x - 1, y);
            case RIGHT: return new Point(x + 1, y);
            default: return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Point point = (Point) o;
        return x == point.x && y == point.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}