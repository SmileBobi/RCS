package com.pinai.rcs.netty.handle;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.constant.VehicleEnableStateType;
import com.pinai.rcs.constant.VehicleMessagePath;
import com.pinai.rcs.constant.VehicleMessageType;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.dto.VehicleRemovedDto;
import com.pinai.rcs.factory.VehicleReceiveStrategyFactory;
import com.pinai.rcs.netty.reply.VehicleInitContent;
import com.pinai.rcs.netty.reply.VehicleReturnMsgPO;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleThreadMsgPO;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import com.pinai.rcs.service.netty.service.VehicleNettyReceiveMsgService;
import com.pinai.rcs.service.VehicleService;
import com.pinai.rcs.service.netty.service.VehicleThreadService;
import io.netty.channel.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Scope("prototype")
@Component
@ChannelHandler.Sharable
public class NettyAgvServerHandler extends SimpleChannelInboundHandler<VehicleMsgBean> {

    @Autowired
    private VehicleStateCacheService vehicleStateCacheService;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    VehicleThreadService vehicleThreadService;

    @Autowired
    private VehicleReceiveStrategyFactory vehicleReceiveStrategyFactory;

    @Autowired
    private EventProducer eventProducer;

    /**
     * 当有连接时
     *
     * @param ctx
     * @throws Exception
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        log.info("vehicle " + channel.remoteAddress() + " begin to join");
        VehicleReturnMsgPO vehicleReturnMsgPO = vehicleStateCacheService.getConnectionInfoByChannel(channel);
        if (vehicleReturnMsgPO == null) {
            vehicleReturnMsgPO = new VehicleReturnMsgPO();
            vehicleReturnMsgPO.setChannel(channel);
            vehicleReturnMsgPO.setVehicleId(IdUtil.simpleUUID());
            vehicleStateCacheService.setVehicleConnectionInfo(vehicleReturnMsgPO);
        }
    }

    /**
     * 建立连接时
     *
     * @param ctx
     * @throws Exception
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        log.info("[" + channel.remoteAddress() + "]: 在线");
    }

    /**
     * 连接断开时
     *
     * @param ctx
     * @throws Exception
     */
    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        VehicleReturnMsgPO vehicleReturnMsgPO = vehicleStateCacheService.getConnectionInfoByChannel(channel);
        if (vehicleReturnMsgPO != null) {
            log.info(channel.remoteAddress() + " vehicleId: " + vehicleReturnMsgPO.getVehicleId() + " 已经离开");
            VehicleRemovedDto removedDto = VehicleRemovedDto.builder().vehicleId(vehicleReturnMsgPO.getVehicleId()).deviceType(vehicleReturnMsgPO.getDeviceType()).build();
            eventProducer.post(IdentifierConstant.VEHICLE_REMOVED, removedDto);
            vehicleStateCacheService.removeVehicleConnectionInfo(vehicleReturnMsgPO.getVehicleId());
            VehicleThreadMsgPO vehicleThreadMsgPO = vehicleStateCacheService.getVehicleThreadMsg(vehicleReturnMsgPO.getVehicleId());
            if (vehicleThreadMsgPO != null) {
                vehicleThreadService.killThread(vehicleReturnMsgPO.getVehicleId());
                vehicleService.updateEnableVehicleState(vehicleReturnMsgPO.getVehicleId(), VehicleEnableStateType.STOP);
            }
        }
    }

    /**
     * 消息写入
     *
     * @param ctx
     * @param msg
     * @throws Exception
     */
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, VehicleMsgBean msg) throws Exception {
        Channel channel = ctx.channel();
        try {
            VehicleReturnMsgPO vehicleReturnMsgPO = vehicleStateCacheService.getConnectionInfoByChannel(channel);
            if (vehicleReturnMsgPO != null) {
                if (msg.getMsgType().equals(VehicleMessageType.INIT)) {
                    String vehicleId = null;
                    String content = msg.getContent();
                    JSONObject jsonObject = JSON.parseObject(content);
                    String amrId = jsonObject.getString("amrId");
                    String agvId = jsonObject.getString("agvId");
                    if (StrUtil.isNotBlank(amrId)) {
                        vehicleId = amrId;
                    }
                    if (StrUtil.isNotBlank(agvId)) {
                        vehicleId = agvId;
                    }
                    if (StrUtil.isBlank(vehicleId)) {
                        log.error("车辆初始化错误 车辆ID 为空");
                        return;
                    }
                    //是否已经创建车辆、获取车辆信息
                    Vehicle vehicle = vehicleService.getVehicleInfo(vehicleId);
                    if (vehicle != null) {
                        VehicleNettyReceiveMsgService strategy = vehicleReceiveStrategyFactory.getStrategy(vehicle.getDeviceType());
                        strategy.msgReceive(msg, vehicleReturnMsgPO.getVehicleId());
                    } else {
                        log.error("vehicle init error vehicleInfo is null");
                        return;
                    }
                } else {
                    /*if (msg.getPath().equals(VehicleMessagePath.DRIVEUNIT_OPERATION_RESULT)) {
                        log.info("AGV路径反馈指令消息推送到RCS处理队列:{}",msg);
                    }*/
                    String vehicleId = vehicleReturnMsgPO.getVehicleId();
                    if (StrUtil.isNotEmpty(vehicleReturnMsgPO.getVehicleId()) && vehicleStateCacheService.getVehicleToRcsMsgQueue(vehicleId) != null) {
                        vehicleStateCacheService.getVehicleToRcsMsgQueue(vehicleId).offer(msg);
                    }
                }
            } else {
                log.error("[" + channel.remoteAddress() + "]: 不存在");
            }
        } catch (Exception e) {
            log.error("接收车辆信息异常！", e);
        }

    }

    /**
     * @param ctx
     * @param evt
     * @throws Exception
     */
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        Channel channel = ctx.channel();
    }

    /**
     * 异常处理
     *
     * @param ctx
     * @param cause
     * @throws Exception
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }
}
