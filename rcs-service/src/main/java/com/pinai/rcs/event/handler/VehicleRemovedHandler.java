package com.pinai.rcs.event.handler;

import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.event.EventConsume;
import com.pinai.rcs.common.event.EventHandler;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.entity.dto.VehicleRemovedDto;
import com.pinai.rcs.event.eneity.TaskMatchEntity;
import com.pinai.rcs.service.TaskMatchService;
import com.pinai.rcs.service.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * eventBus任务离线监听
 */
@EventConsume(identifier = IdentifierConstant.VEHICLE_REMOVED)
@Component
@Slf4j
public class VehicleRemovedHandler implements EventHandler<VehicleRemovedDto> {
    @Autowired
    private WebSocketServer webSocketServer;

    @Override
    public boolean process(VehicleRemovedDto removedDto) {
        log.info("[{}] 车辆: [ {} ] 离线通知", removedDto.getDeviceType(), removedDto.getVehicleId());
        if (StrUtil.isBlank(removedDto.getDeviceType())) {
            log.error("车辆 [ {} ]  离线类型 is null", removedDto.getVehicleId());
            return false;
        }
        if (removedDto.getDeviceType().equals(DeviceTypeEnum.AGV.getDeviceType())) {
            webSocketServer.GetDeleteVehicle(removedDto.getVehicleId());
        }
        if (removedDto.getDeviceType().equals(DeviceTypeEnum.AMR.getDeviceType())) {
            webSocketServer.GetDeleteAMRVehicle(removedDto.getVehicleId());
        }
        return true;
    }
}
