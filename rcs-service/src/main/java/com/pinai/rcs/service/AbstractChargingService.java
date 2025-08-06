package com.pinai.rcs.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.pinai.rcs.constant.ChargingQueueEnum;
import com.pinai.rcs.constant.SubTaskTypeEnum;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.ChargeTaskReceiveDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

/**
 * 车辆充电检查服务
 *
 * @author pinai
 * @date 2021/11/04
 */
@Slf4j
public abstract class AbstractChargingService {

    @Autowired
    private VehicleChargingService vehicleChargingService;

    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Autowired
    private ChargerService chargerService;

    @Autowired
    private ChargerQueueService chargerQueueService;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private SubTaskService subTaskService;

    /**
     * 车辆开始充电
     */
    public void startCharging() {
        Long mapId = queryEnableMap();
        if (mapId == null) {
            log.error("当前没有启动的地图");
            return;
        }
        //查询空闲或者待充电充电桩
        Queue<String> idleCharger = chargerService.getMapCharger(mapId);
        if (idleCharger.isEmpty()) {
            log.error("没有空闲或待充电充电桩！");
            return;
        }
//        Queue<String> idleCharger = chargerService.getMapIdleCharger(mapId);
//        if (idleCharger.isEmpty()) {
//            log.error("没有空闲充电桩！");
//            return;
//        }
        List<ChargerQueue> queueList = getVehicleChargingQueueList();
        if (CollUtil.isEmpty(queueList)) {
            return;
        }
        List<ChargerQueue> chargingQueueList = queueList.stream().filter(query -> query.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_WAIT.getType())).collect(Collectors.toList());
        if (CollUtil.isEmpty(chargingQueueList)) {
            log.error("车辆充电队列列表为空！");
            return;
        }
        for (ChargerQueue chargerQueue : chargingQueueList) {
            if (idleCharger.isEmpty()) {
                break;
            }
            String chargerId = idleCharger.poll();
            String vehicleId = chargerQueue.getVehicleId();
            VehicleCurrent vehicleCurrent = vehicleCurrentService.getVehicleCurrentInfo(vehicleId);
            if (ObjectUtil.isEmpty(vehicleCurrent)) {
                log.error("发送充电指令时、查询车辆[ {} ] 实时信息为 null", vehicleId);
                continue;
            }
            //查询车辆当前实时状态、如果当前车辆不是空闲或者待充电的状态、直接执行下一个车辆充电任务
            if ((VehicleStateInfo.IDLE.equals(vehicleCurrent.getState())
                    || VehicleStateInfo.NEED_CHARGING.equals(vehicleCurrent.getState()))) {
                vehicleChargingService.changeChargerAndQueue(chargerQueue, chargerId, vehicleId, () -> checkSendChargingTask(vehicleId, chargerId, chargerQueue.getDeviceType()));
            } else if(VehicleStateInfo.EXECUTING.equals(vehicleCurrent.getState())){
                //当车辆为执行状态时，检测子任务是否为充电任务
                //获取当前子任务
                Vehicle vehicleInfo = vehicleService.getVehicleInfo(vehicleId);
                if(SubTaskTypeEnum.CHARGE.getType().equals(subTaskService.getInfo(vehicleInfo.getSubTaskId()).getStatus())){
                    log.error("车辆[ {} ]子任务为充电任务", vehicleId);
                    vehicleChargingService.changeChargerAndQueue(chargerQueue, chargerId, vehicleId, () -> checkSendChargingTask(vehicleId, chargerId, chargerQueue.getDeviceType()));
                }
            }else {
                log.error("车辆[ {} ] 不是【空闲】【待充电的状态】、暂不充电", vehicleId);
            }
        }
    }


    public void stopCharging(ChargerStrategy chargerStrategy) {
        List<ChargerQueue> queues = getVehicleChargingQueueList();
        if (CollUtil.isEmpty(queues)) {
            return;
        }
        //获取待释放的队列、从任务队列表移除、并通知充电桩改为空闲状态
        List<ChargerQueue> removeList = queues.stream().filter(queue -> queue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_END.getType())).collect(Collectors.toList());
        removeList.forEach(queue -> vehicleChargingService.removeQueueAndChangeCharger(queue));
        //执行充电的任务队列
        List<ChargerQueue> chargingTaskList = queues.stream().filter(queue -> queue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_START.getType())).collect(Collectors.toList());
            if (CollUtil.isEmpty(chargingTaskList)) {
            return;
        }
        for (ChargerQueue chargerQueue : chargingTaskList) {
            if (!chargerQueueService.checkChargingComplete(chargerStrategy, chargerQueue)) {
                continue;
            }
            String chargerId = chargerQueue.getChargerId();
            String vehicleId = chargerQueue.getVehicleId();
            //充电桩信息
            Charger charger = chargerService.getByChargerId(chargerId);
            //车辆反馈信息
            VehicleCurrent current = vehicleCurrentService.getById(vehicleId);
            if (ObjectUtil.isEmpty(charger) || ObjectUtil.isEmpty(current)) {
                log.error("小车编号为 [ {} ] , 获取充电桩信息或车辆反馈信息异常", vehicleId);
                continue;
            }

            sendStopChargeTask(current, charger, chargerQueue);
        }
    }

    public boolean updateChargingStateEnd(String vehicleId) {
        //将队列修改为待移除状态、下次定时任务：释放充电桩、删除任务队列
        boolean updateResult = chargerQueueService.updateByVehicleIdStatus(vehicleId, ChargingQueueEnum.CHARGING_QUEUE_END.getType());
        log.info("停止充电指令已经发送、更新充电队列为【待移除】状态结果：[ {} ]", updateResult);
        return updateResult;
    }


    /**
     * 检查发送充电任务
     *
     * @param vehicleId  车辆标识
     * @param chargerId  充电器id
     * @param deviceType 设备类型
     * @return boolean
     */
    protected abstract ChargeTaskReceiveDto checkSendChargingTask(String vehicleId, String chargerId, String deviceType);

    /**
     * 发送停止充电任务
     *
     * @param current      当前的
     * @param charger      自主移动小车充电器
     * @param chargerQueue 充电器队列
     * @return boolean
     */
    protected abstract boolean sendStopChargeTask(VehicleCurrent current, Charger charger, ChargerQueue chargerQueue);

    /**
     * 得到车辆充电队列列表
     *
     * @return {@link List<ChargerQueue>}
     */
    protected abstract List<ChargerQueue> getVehicleChargingQueueList();

    /**
     * 查询启用地图
     *
     * @return boolean
     */
    protected abstract Long queryEnableMap();
}
