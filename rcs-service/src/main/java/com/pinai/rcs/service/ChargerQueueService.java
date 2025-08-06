package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.ChargerQueue;
import com.pinai.rcs.entity.db.ChargerStrategy;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;

import java.util.List;
import java.util.Map;

public interface ChargerQueueService extends IService<ChargerQueue> {

    /**
     * 获取待充电AGV车辆
     *
     * @return {@link List<ChargerQueue>}
     */
    List<ChargerQueue> getAwaitChargeAgvVehicle();

    /**
     * 得到车辆充电队列列表
     *
     * @param deviceType 设备类型
     * @return {@link List<ChargerQueue>}
     */
    List<ChargerQueue> getVehicleChargingQueueList(String deviceType);

    /**
     * 获取页面任务队列
     *
     * @param pageNo   页面没有
     * @param pageSize 页面大小
     * @return {@link List<ChargerQueue>}
     */
    Page<ChargerQueue> getPageTaskQueue(int pageNo, int pageSize);

    /**
     * 通过车辆id状态更新
     *
     * @param vehicleId 车辆标识
     * @param status    状态
     * @return boolean
     */
    boolean updateByVehicleIdStatus(String vehicleId, String status);

    /**
     * 充电队列绑定充电器id
     *
     * @param id        id
     * @param chargerId 充电器id
     * @return boolean
     */
    boolean chargingQueueBindChargerId(Integer id, String chargerId);

    /**
     * 通过车辆id获取充电队列
     *
     * @param vehicleId 车辆标识
     * @return {@link ChargerQueue}
     */
    ChargerQueue getChargeQueue(String vehicleId);

    /**
     * 队列开始充电
     *
     * @param vehicleId 车辆标识
     * @return boolean
     */
    boolean queueStartCharge(String vehicleId);

    /**
     * 队列停止充电
     *
     * @param id 队列ID
     * @return boolean
     */
    boolean queueStopCharge(Integer id);


    /**
     * 更新队列电量
     *
     * @param id  车辆标识
     * @param kwh 千瓦时
     * @return boolean
     */
    boolean updateChargerQueueKwh(Integer id, double kwh);

    /**
     * 置顶充电任务
     *
     * @param id id
     * @return boolean
     */
    boolean topChargeTask(Long id);


    /**
     * 创建充电队列
     *
     * @param chargerStrategy 充电器的策略
     */
    void createChargingQueue(ChargerStrategy chargerStrategy);

    /**
     * 创建充电队列
     *
     * @param vehicleCurrent 车辆当前的信息
     * @return boolean
     */
    boolean createChargingQueue(VehicleCurrent vehicleCurrent);


    /**
     * 检查创建充电队列
     *
     * @param vehicle 车辆
     * @return {@link String}
     */
    String checkCreateChargingQueue(Vehicle vehicle);


    /**
     * 检查创建充电队列
     *
     * @param strategy       策略
     * @param vehicleCurrent 车辆当前的
     * @param vehicle        车辆
     * @return boolean
     */
    boolean checkCreateChargingQueue(ChargerStrategy strategy, VehicleCurrent vehicleCurrent, Vehicle vehicle);

    /**
     * 检查充电完成
     *
     * @param chargerStrategy 充电器的策略
     * @param chargerQueue    充电器队列
     * @return boolean
     */
    boolean checkChargingComplete(ChargerStrategy chargerStrategy, ChargerQueue chargerQueue);

    /**
     * 退出充电任务
     *
     * @param queueId 任务队列id
     * @return boolean
     */
    boolean exitChargingTask(String queueId);
}
