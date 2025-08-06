package com.pinai.rcs.common;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.VehicleMessagePath;
import com.pinai.rcs.constant.VehicleMessageType;
import com.pinai.rcs.constant.VehicleOperationResult;
import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;

/**
 * 车辆消息初始化工厂
 *
 * @author pinai
 * @date 2021/10/11
 */
public class VehicleMsgFactory {

    public static VehicleMsgBean newAgvInitRespMessage() {
        VehicleMsgBean respMsg = new VehicleMsgBean();
        respMsg.setId(IdUtil.simpleUUID());
        respMsg.setMsgType(VehicleMessageType.INIT);
        respMsg.setPath(null);
        return respMsg;
    }

    public static VehicleMsgBean newAmrInitRespMessage() {
        VehicleMsgBean respMsg = new VehicleMsgBean();
        respMsg.setId(IdUtil.simpleUUID());
        respMsg.setMsgType(VehicleMessageType.INIT);
        respMsg.setPath(null);
        return respMsg;
    }

    public static VehicleMsgBean newAmrCheckChargingMessage(String result) {
        VehicleMsgBean respMsg = new VehicleMsgBean();
        respMsg.setId(IdUtil.simpleUUID());
        respMsg.setMsgType(VehicleMessageType.DATA);
        respMsg.setPath(VehicleMessagePath.DRIVEUNIT_CHARGER);
        respMsg.setContent(result);
        return respMsg;
    }

    public static VehicleSubTaskPO initVehicleAmrSubTask(String taskType) {
        return VehicleSubTaskPO.builder()
                .operationId(IdUtil.simpleUUID())
                .generalType(taskType)
                .startTime(DateUtil.now())
                .deviceTypeEnum(DeviceTypeEnum.AMR)
                .taskState(VehicleOperationResult.SEND)
                .build();
    }

    public static VehicleSubTaskPO initVehicleAmrSubTask(String taskType, String vehicleId, double theta, int x, int y) {
        VehicleSubTaskPO task = initVehicleAmrSubTask(taskType);
        task.setVehicleId(vehicleId);
        task.setTheta(theta);
        task.setX(x);
        task.setY(y);
        return task;
    }

    public static VehicleMsgBean initAgvSendMessage(VehicleOperationFeedback feedback) {
        VehicleMsgBean bean = new VehicleMsgBean();
        bean.setId(IdUtil.simpleUUID());
        bean.setMsgType(VehicleMessageType.DATA);
        bean.setPath(VehicleMessagePath.DRIVEUNIT_COMMAND);
        bean.setContent(JSONObject.toJSONString(feedback));
        return bean;
    }

    public static VehicleMsgBean initAmrSendMessage(AmrInstructionIssuedDto instructionIssuedDto) {
        return VehicleMsgBean.builder()
                .id(IdUtil.simpleUUID())
                .msgType(VehicleMessageType.DATA)
                .path(VehicleMessagePath.DRIVEUNIT_COMMAND)
                .content(JSONObject.toJSONString(instructionIssuedDto))
                .build();
    }

}
