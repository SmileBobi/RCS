package com.pinai.rcs.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.pinai.rcs.common.VehicleMsgFactory;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.constant.VehicleResponseCode;
import com.pinai.rcs.converter.VehicleDispatchConverter;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleReturnMsgPO;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.abstractoperation.AmrVehicleAnalysisTask;
import com.pinai.rcs.service.netty.service.VehicleAmrInstructionService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import io.netty.channel.ChannelFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 车辆调度服务
 *
 * @author pinai
 * @date 2021/07/22
 */
@Service
@Slf4j
public class VehicleDispatchServiceImpl implements VehicleDispatchService {
    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Autowired
    private ShelfService shelfService;

    @Autowired
    private PointService pointService;

    @Autowired
    private VehicleOperationService vehicleOperationService;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private ChargerQueueService chargerQueueService;

    @Autowired
    private VehicleStateCacheService cacheService;

    @Autowired
    private VehicleAmrInstructionService instructionService;

    @Autowired
    private AmrVehicleAnalysisTask amrVehicleAnalysisTask;


    @Override
    public boolean sendTask(VehicleOperationFeedback operationFeedback) {
        String agvId = operationFeedback.getAgvId();
        VehicleReturnMsgPO vehicleReturnMsgPO = cacheService.getConnectionInfoByChannel(agvId);
        if (ObjectUtil.isEmpty(vehicleReturnMsgPO)) {
            return false;
        }
        VehicleMsgBean vehicleMsgBean = VehicleMsgFactory.initAgvSendMessage(operationFeedback);
        vehicleReturnMsgPO.getChannel().writeAndFlush(vehicleMsgBean).addListener((ChannelFuture writeFuture) -> {
            //消息发送成功
            if (writeFuture.isSuccess()) {
                log.info("vehicleId：[ {} ] 指令 => [ {} ] success", agvId, vehicleMsgBean);
            } else {
                log.info("vehicleId：[ {} ] 指令 => [ {} ] send fail", agvId, vehicleMsgBean);
            }
        });
        return Boolean.TRUE;
    }

    @Override
    public boolean createInstruction(String vehicleId, VehicleOperationEnum vehicleOperationEnum) {
        boolean result = false;
        Vehicle vehicleInfo = vehicleService.getVehicleInfo(vehicleId);
        if (ObjectUtil.isEmpty(vehicleInfo)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_NOT_EXIST, vehicleId);
        }
        VehicleCurrent vehicleCurrentInfo = vehicleCurrentService.getById(vehicleId);
        if (ObjectUtil.isNull(vehicleCurrentInfo)) {
            log.info("车辆调度、车辆实时信息 [ {} ] 不存在", vehicleId);
            throw new BusinessException(VehicleResponseCode.VEHICLE_CURRENT_NOT_EXIST, vehicleId);
        }
        if (vehicleInfo.getDeviceType().equals(DeviceTypeEnum.AGV.getDeviceType()) && ObjectUtil.isNull(pointService.getPointWithinUncertainty(vehicleCurrentInfo.getX(), vehicleCurrentInfo.getY()))) {
            log.info("车辆调度、车辆点信息 [ {} ] 不存在", vehicleId);
            throw new BusinessException(VehicleResponseCode.VEHICLE_POINT_NOT_EXIST, vehicleId);
        }
        switch (vehicleOperationEnum) {
            case AMR_INITIAL_POSE:
                break;
            case AMR_CHARGE:
                if (!chargerQueueService.checkCreateChargingQueue(vehicleInfo).equals(VehicleResponseCode.VEHICLE_CHECK_CHARGING_SUCCESS.getMessage())) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_NOT_IDLE_STATE, vehicleId);
                }
                result = chargerQueueService.createChargingQueue(vehicleCurrentInfo);
                break;
            default:
                log.error("车辆[ {} ] 执行 [ {} ] 指令暂未处理！", vehicleId, vehicleOperationEnum);
                break;
        }
        return result;
    }

    @Override
    public VehicleDispatchDto getVehicleInfo(String vehicleId) {
        VehicleCurrent vehicleCurrentInfo = vehicleCurrentService.getVehicleCurrentInfo(vehicleId);
        Vehicle vehicle = vehicleService.getVehicleInfo(vehicleId);
        return VehicleDispatchConverter.INSTANCE.getVehicleInfo(vehicle, vehicleCurrentInfo);
    }
}
