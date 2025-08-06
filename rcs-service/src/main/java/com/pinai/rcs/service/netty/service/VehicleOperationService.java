package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.netty.reply.Coordinate;
import org.apache.poi.ss.formula.functions.T;

import java.util.List;

/**
 * 车辆操作服务
 *
 * @author pinai
 * @date 2021/06/28
 */
public interface VehicleOperationService {
    /**
     * 移动
     *
     * @param x
     * @param y
     * @param vehicleId
     * @return
     */
    boolean move(int x, int y, String vehicleId);

    /**
     * 路径
     *
     * @param coordinateList
     * @param vehicleId
     * @return
     */
    boolean route(List<Coordinate> coordinateList, String vehicleId);


    /**
     * 暂停
     *
     * @return
     */
    boolean pause(String vehicleId);


    /**
     * 顶升托盘
     *
     * @param qrCode    货架二维码
     * @param vehicleId 车辆标识
     * @return boolean
     */
    boolean liftUp(String qrCode, String vehicleId);

    /**
     * 下降托盘
     *
     * @return
     */
    boolean putDown(String vehicleId,String qrCode);

    /**
     * 充电
     *
     * @param evChargeDirection
     * @param vehicleId
     * @return
     */
    boolean charge(int evChargeDirection, String vehicleId);

    /**
     * 停止充电
     *
     * @param vehicleId
     * @return
     */
    boolean stopCharge(String vehicleId);

    /**
     * 路径重新规划
     *
     * @param vehicleId
     * @return
     */
    boolean anewRoutePlanning(String vehicleId);

    /**
     * 恢复任务
     *
     * @param vehicleId
     * @return
     */
    boolean recover(String vehicleId);

    /**
     * 停止，取消当前所有任务
     *
     * @param vehicleId
     * @return
     */
    boolean stop(String vehicleId);
}
