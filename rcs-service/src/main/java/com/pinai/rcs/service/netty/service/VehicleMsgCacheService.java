package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import org.apache.poi.ss.formula.functions.T;

/**
 * 车辆信息处理服务
 *
 * @author pinai
 * @date 2021/06/28
 */
public interface VehicleMsgCacheService {

    /**
     * 得到当前车辆实时信息
     *
     * @param vehicleId 车辆标识
     * @return {@link VehicleCurrent}
     */
    VehicleCurrent getVehicleCurrent(String vehicleId);


    /**
     * 设置车辆当前的实时信息
     *
     * @param vehicleCurrent 车辆当前的
     * @return boolean
     */
    boolean setVehicleCurrent(VehicleCurrent vehicleCurrent);

    /**
     * 得到车辆信息
     *
     * @param vehicleId 车辆标识
     * @return {@link Vehicle}
     */
    Vehicle getVehicleInfo(String vehicleId);

    /**
     * 保存车辆任务
     *
     * @param task      任务
     * @param vehicleId 车辆标识
     * @return boolean
     */
    boolean saveVehicleTask(VehicleSubTaskPO task, String vehicleId);

    /**
     * 获得车辆的任务
     *
     * @param vehicleId 车辆标识
     * @return {@link VehicleSubTaskPO}
     */
    VehicleSubTaskPO getVehicleTask(String vehicleId);

    /**
     * 删除车辆任务
     *
     * @param vehicleId 车辆标识
     * @return boolean
     */
    boolean delVehicleTask(String vehicleId);

    /**
     * 获取车辆暂停消息
     *
     * @param vehicleId 车辆标识
     * @return {@link String}
     */
    String getVehiclePauseMsg(String vehicleId);

    /**
     * 设置车辆暂停消息
     *
     * @param vehicleId 车辆标识
     * @param time      时间
     * @return boolean
     */
    boolean setVehiclePauseMsg(String vehicleId, String time);

    /**
     * 删除车辆暂停消息
     *
     * @param vehicleId 车辆标识
     * @return boolean
     */
    boolean delVehiclePauseMsg(String vehicleId);
}
