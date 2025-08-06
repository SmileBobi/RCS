package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.ChargerQueue;
import com.pinai.rcs.entity.dto.ChargeTaskReceiveDto;

import java.util.List;
import java.util.Queue;
import java.util.function.Supplier;

/**
 * 车辆充电服务
 *
 * @author pinai
 * @date 2021/11/04
 */
public interface VehicleChargingService {

    /**
     * 改变充电器和队列
     *
     * @param chargerQueue            充电器队列
     * @param chargerId               充电器id
     * @param vehicleId               车辆标识
     * @param checkCreateChargingTask 检查创建充电任务
     */
    public void changeChargerAndQueue(ChargerQueue chargerQueue, String chargerId, String vehicleId, Supplier<ChargeTaskReceiveDto> checkCreateChargingTask);

    /**
     * 删除队列和修改充电器
     *
     * @param queue 队列
     */
    public void removeQueueAndChangeCharger(ChargerQueue queue);
}
