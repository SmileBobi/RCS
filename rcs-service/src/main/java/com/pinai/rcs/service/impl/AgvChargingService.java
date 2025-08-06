package com.pinai.rcs.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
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
public class AgvChargingService extends AbstractChargingService {

    @Autowired
    private WarehouseMapService warehouseMapService;

    @Autowired
    private ChargerQueueService queueService;

    @Autowired
    private PointService pointService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ChargerService chargerService;

    public void start() {
        startCharging();
    }

    public void stop(ChargerStrategy chargerStrategy) {
        stopCharging(chargerStrategy);
    }

    @Override
    public List<ChargerQueue> getVehicleChargingQueueList() {
        return queueService.getVehicleChargingQueueList(DeviceTypeEnum.AGV.getDeviceType());
    }

    @Override
    public boolean sendStopChargeTask(VehicleCurrent current, Charger charger, ChargerQueue chargerQueue) {
        PointDO pointDO = pointService.getPointWithinUncertainty(current.getX(), current.getY());
        log.info("是否发送离开充电桩指令,坐标信息： [ {} ] 、充电桩信息 [ {} ] ", pointDO, charger);
        //找不到坐标说明小车在移动中
        if (pointDO == null) {
            log.error("stop charging check 车辆[ {} ]找不到坐标", current.getVehicleId());
            return false;
        }
        //TODO:充电点和车辆点不一致的时候、如果车辆不是充电中的状态、直接清除此条数据
       /* if (!charger.getPointId().equals(pointDO.getId())) {
            log.error("stop charging check 车辆[ {} ]实时坐标跟充电桩坐标点不相同", current.getVehicleId());
            return false;
        }*/
        PointDO restPoint = pointService.getRestPoint(pointDO.getId());
        StopChargeTaskReceiveDto receiveDto = StopChargeTaskReceiveDto.builder().vehicleId(chargerQueue.getVehicleId()).mapId(restPoint.getMapId()).destination(restPoint.getId()).deviceType(chargerQueue.getDeviceType()).build();
        //发送停止充电任务
        TaskDO stopChargeTask = taskService.createStopChargeTask(receiveDto);
        return ObjectUtil.isNotNull(stopChargeTask) ? updateChargingStateEnd(current.getVehicleId()) : Boolean.FALSE;
    }

    @Override
    public Long queryEnableMap() {
        WarehouseMap enableMap = warehouseMapService.getEnableMap();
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
        PointDO pointDO = pointService.getById(charger.getPointId());
        Long mapId = pointDO.getMapId();
        if (mapId == null) {
            log.error("sendChargerTask method get mapId is null");
            return null;
        }
        if (StrUtil.isBlank(charger.getOrientation())) {
            log.error("充电桩充电方向 is null");
            return null;
        }
        return builder.mapId(mapId).destination(pointDO.getId()).build();
    }
}
