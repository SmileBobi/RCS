package com.pinai.rcs.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.ChargeTaskReceiveDto;
import com.pinai.rcs.entity.dto.StopChargeTaskReceiveDto;
import com.pinai.rcs.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AGV移动小车充电服务impl
 *
 * @author pinai
 * @date 2021/11/04
 */
@Service
@Slf4j
public class AmrChargingService extends AbstractChargingService {

    @Autowired
    private AmrMapService amrMapService;

    @Autowired
    private ChargerQueueService queueService;

    @Autowired
    private PointService pointService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ChargerService chargerService;

    @Autowired
    private AmrPointService amrPointService;

    public void start() {
        startCharging();
    }

    public void stop(ChargerStrategy chargerStrategy) {
        stopCharging(chargerStrategy);
    }


    @Override
    public List<ChargerQueue> getVehicleChargingQueueList() {
        return queueService.getVehicleChargingQueueList(DeviceTypeEnum.AMR.getDeviceType());
    }

    @Override
    public boolean sendStopChargeTask(VehicleCurrent current, Charger charger, ChargerQueue chargerQueue) {
        AmrPoint amrRestPoint = pointService.getAmrRestPoint();
        if (ObjectUtil.isNull(amrRestPoint)) {
            log.error("车辆[ {} ]发送停止充电任务,获取休息点失败", current.getVehicleId());
            return false;
        }
        StopChargeTaskReceiveDto receiveDto = StopChargeTaskReceiveDto.builder().vehicleId(chargerQueue.getVehicleId()).mapId(amrRestPoint.getMapId()).destination(amrRestPoint.getId()).deviceType(chargerQueue.getDeviceType()).build();
        TaskDO stopChargeTask = taskService.createStopChargeTask(receiveDto);
        //发送停止充电任务
        return ObjectUtil.isNotNull(stopChargeTask) ? updateChargingStateEnd(current.getVehicleId()) : Boolean.FALSE;
    }

    @Override
    public Long queryEnableMap() {
        AmrMap enableMap = amrMapService.getEnableMap();
        if (ObjectUtil.isNotEmpty(enableMap)) {
            return enableMap.getId();
        }
        return null;
    }

    @Override
    protected ChargeTaskReceiveDto checkSendChargingTask(String vehicleId, String chargerId, String deviceType) {
        ChargeTaskReceiveDto.ChargeTaskReceiveDtoBuilder<?, ?> builder = ChargeTaskReceiveDto.builder().vehicleId(vehicleId).deviceType(deviceType);
        Charger charger = chargerService.getByChargerId(chargerId);
        if (ObjectUtil.isEmpty(charger)) {
            return null;
        }
        AmrPoint point = amrPointService.getById(charger.getPointId());
        if (ObjectUtil.isEmpty(point)) {
            return null;
        }
        return builder.mapId(point.getMapId()).destination(point.getId()).build();
    }
}
