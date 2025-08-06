package com.pinai.rcs.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.pinai.rcs.constant.ChargerResponseCode;
import com.pinai.rcs.service.VehicleChargingService;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.ChargingStateTypeEnum;
import com.pinai.rcs.entity.db.ChargerQueue;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.ChargeTaskReceiveDto;
import com.pinai.rcs.service.ChargerService;
import com.pinai.rcs.service.ChargerQueueService;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Supplier;

/**
 * 车辆充电服务
 *
 * @author pinai
 * @date 2021/11/04
 */
@Service
@Slf4j
public class VehicleChargingServiceImpl implements VehicleChargingService {

    @Autowired
    private ChargerQueueService queueService;

    @Autowired
    private ChargerService chargerService;

    @Autowired
    private TaskService taskService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeChargerAndQueue(ChargerQueue chargerQueue, String chargerId, String vehicleId, Supplier<ChargeTaskReceiveDto> createChargingTask) {
        if (!queueService.chargingQueueBindChargerId(chargerQueue.getId(), chargerId)) {
            log.error("充电队列 [ {} ] 绑定充电桩异常", chargerQueue.getId());
            throw new BusinessException(ChargerResponseCode.QUEUE_BIND_ERROR, chargerQueue.getId());
        }
        log.info("充电队列绑定充电桩 [ {} ] 成功", chargerId);
        if (!chargerService.updateChargerStatus(chargerId, ChargingStateTypeEnum.AWAIT.getStateType())) {
            log.error("充电桩编号[  {} ] 修改状态为待充电状态异常", chargerId);
            throw new BusinessException(ChargerResponseCode.CHARGER_CHARGE_STATUS, chargerId, ChargingStateTypeEnum.AWAIT.getStateDesc());
        }
        log.info("修改数据库中改充电桩的状态属性，由01(空闲)变为03(等待接入),充电桩编号 [ {} ]", chargerId);
        ChargeTaskReceiveDto chargeTaskReceiveDto = createChargingTask.get();
        if (ObjectUtil.isEmpty(chargeTaskReceiveDto)) {
            throw new BusinessException(ChargerResponseCode.CHARGING_TASK_SEND__CHECK_ERROR, vehicleId);
        }
        boolean result = createChargeTask(chargeTaskReceiveDto);
        if (!result) {
            throw new BusinessException(ChargerResponseCode.CHARGING_TASK_SEND_ERROR, vehicleId);
        }
        log.info("小车编号为 {} 分配充电任务成功,充电桩编号 {}", vehicleId, chargerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeQueueAndChangeCharger(ChargerQueue queue) {
        boolean removeResult = queueService.removeById(queue.getId());
        if (!removeResult) {
            log.error("移除充电队列[ {} ]异常", queue.getId());
            throw new BusinessException(ChargerResponseCode.QUEUE_BIND_ERROR, queue.getId());
        }
        log.info("移除充电任务 [ {} ] 成功", queue.getId());
        //充电任务结束、还原充电桩的状态为 【空闲】
        if (!chargerService.updateChargerStatus(queue.getChargerId(), ChargingStateTypeEnum.IDLE.getStateType())) {
            log.error("充电桩编号[  {} ] 修改状态为待充电状态异常", queue.getChargerId());
            throw new BusinessException(ChargerResponseCode.CHARGER_CHARGE_STATUS, queue.getChargerId(), ChargingStateTypeEnum.IDLE.getStateDesc());
        }
        log.info("充电桩[ {} ]变更为空闲状态成功", queue.getChargerId());
    }

    /**
     * 发送充电的任务
     *
     * @param chargeTaskReceiveDto 负责任务接收dto
     * @return boolean
     */
    private boolean createChargeTask(ChargeTaskReceiveDto chargeTaskReceiveDto) {
        //创建充电任务
        TaskDO chargeTask;
        try {
            chargeTask = taskService.createChargeTask(chargeTaskReceiveDto);
        } catch (Exception e) {
            return false;
        }
        return ObjectUtil.isNotEmpty(chargeTask);
    }
}
