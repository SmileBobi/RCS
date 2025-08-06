package com.pinai.rcs.entity.dto;

import com.pinai.rcs.constant.PointDirectionEnum;
import com.pinai.rcs.netty.reply.Coordinate;

public class AlgorithmMapInfo {

    /**
     * 障碍物权重值
     */
    private static final int OBSTACLE = 255;

    /**
     * 默认权重值
     */
    private static final int DEFAULT_WEIGHT = 1;

    /**
     * 行数
     */
    private int lineNum;

    /**
     * 列数
     */
    private int colNum;

    /**
     * 点数据，前8位点权重值，后4位是方向
     */
    private int[][] pointData;

    public AlgorithmMapInfo(int lineNum, int colNum) {
        this.lineNum = lineNum;
        this.colNum = colNum;
        this.pointData = new int[lineNum][colNum];
        // 设置默认权重值
        for (int i = 0; i < lineNum; i++) {
            for (int j = 0; j < colNum; j++) {
                setWeight(j, i, DEFAULT_WEIGHT);
            }
        }
    }

    private boolean validateCoordinate(int x, int y) {
        return x < 0 || x >= colNum || y < 0 || y >= lineNum;
    }

    public void setWeight(int x, int y, int weight) {
        if (validateCoordinate(x, y)) {
            return;
        }
        int data = pointData[y][x];
        data = (weight << 4) + (data & 0xf);
        pointData[y][x] = data;
    }

    public void increWeight(int x, int y, int weight) {
        if (validateCoordinate(x, y)) {
            return;
        }
        int oldWeight = getWeight(x, y);
        int newWeight = weight + oldWeight;
        newWeight = Math.min(newWeight, OBSTACLE);
        setWeight(x, y, newWeight);
    }

    public int getWeight(int x, int y) {
        if (validateCoordinate(x, y)) {
            return OBSTACLE;
        }
        return pointData[y][x] >> 4;
    }

    public void setDir(int x, int y, int dir) {
        if (validateCoordinate(x, y)) {
            return;
        }
        int data = pointData[y][x];
        data = data >> 4;
        data = data << 4;
        data = data + (dir & 0xf);
        pointData[y][x] = data;
    }

    public int getDir(int x, int y) {
        if (validateCoordinate(x, y)) {
            return PointDirectionEnum.NONE.getDirection();
        }
        return pointData[y][x] & 0xf;
    }

    public void descDir(int x, int y, int dir) {
        if (validateCoordinate(x, y)) {
            return;
        }
        int oldDir = getDir(x, y);
        // 如果之前不支持这个方向，则取消修改
        if ((oldDir & dir) == 0) {
            return;
        }
        int newDir = oldDir - dir;
        setDir(x, y, newDir);
    }

    public int getDir(Coordinate point) {
        return this.getDir(point.getX(), point.getY());
    }

    public void setObstacle(int x, int y) {
        this.setWeight(x, y, OBSTACLE);
    }

    public void setDefaultWeight(int x, int y) {
        this.setWeight(x, y, DEFAULT_WEIGHT);
    }

    /**
     * 是否障碍物
     *
     * @param x x坐标
     * @param y y坐标
     * @return 如果是障碍物的话，返回true，否则返回false
     */
    public boolean isObstacle(int x, int y) {
        return getWeight(x, y) == OBSTACLE;
    }

}
