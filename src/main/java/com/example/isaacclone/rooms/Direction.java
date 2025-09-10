package com.example.isaacclone.rooms;

public enum Direction {
    TOP, BOTTOM, LEFT, RIGHT;

    // 获取相反方向
    public Direction getOpposite() {
        switch (this) {
            case TOP: return BOTTOM;
            case BOTTOM: return TOP;
            case LEFT: return RIGHT;
            case RIGHT: return LEFT;
            default: return null;
        }
    }
}
