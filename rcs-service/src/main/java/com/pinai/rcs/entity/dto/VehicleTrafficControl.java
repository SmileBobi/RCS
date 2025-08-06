package com.pinai.rcs.entity.dto;

import com.pinai.rcs.netty.reply.Coordinate;
import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class VehicleTrafficControl implements Serializable {

    /**
     * 车辆停止时间，用于判断重新路径规划的时间
     */
    private Long vehicleStopTime;

    /**
     * 上一次命令发送到达的点
     */
    private Coordinate lastCommandPoint;

    /**
     * 上一次命令的时间
     */
    private Long lastCommandTime;

    /**
     * 上次重新路径规划的时间
     */
    private Long rerouteTime;

    /**
     * 车辆消失时间
     */
    private Long disappearTime;

    /**
     * 锁定的点列表
     */
    private Set<Coordinate> lockPointList;

    /**
     * 上一次的车辆信息
     */
    private VehicleAlgDto lastMessage;

    public boolean addLockPoint(Coordinate coordinate) {
        if (lockPointList == null) {
            lockPointList = new HashSet<>();
        }
        return lockPointList.add(coordinate);
    }

    public void setLastCommandPoint(Coordinate lastCommandPoint) {
        if (lastCommandPoint == null) {
            this.lastCommandTime = null;
        } else {
            this.lastCommandTime = System.currentTimeMillis();
        }
        this.lastCommandPoint = lastCommandPoint;
    }
}
