package com.pinai.rcs.service.abstractoperation;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.VehicleResponseCode;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import com.pinai.rcs.factory.VehicleReceiveStrategyFactory;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleReturnMsgPO;
import com.pinai.rcs.service.VehicleDispatchService;
import com.pinai.rcs.service.VehicleService;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import com.pinai.rcs.service.netty.service.VehicleThreadService;
import io.netty.channel.ChannelFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 抽象的消息处理
 *
 * @author pinai
 * @date 2021/11/26
 */
@Slf4j
public abstract class AbstractMessageProcessing<T> {

    @Autowired
    protected VehicleDispatchService dispatchService;

    @Autowired
    protected VehicleStateCacheService vehicleStateCacheService;

    @Autowired
    protected VehicleService vehicleService;

    @Autowired
    protected VehicleThreadService vehicleThreadService;

    @Autowired
    protected VehicleReceiveStrategyFactory vehicleReceiveStrategyFactory;

    @Autowired
    protected EventProducer eventProducer;

    /**
     * 车辆补发次数上限
     */
    private static final int AGV_WORK_AROUNND_NUM_LIMIT = 20;

    /**
     * 车辆收到任务但状态为空闲确认时间
     */
    private static final int AGV_TASK_TIME_LIMIT = 5;

    /**
     * 补发时间间隔/分钟
     */
    private static final int REISSUE_INTERVAL = 2;

    /**
     * 初始化消息
     *
     * @param t t
     * @return boolean
     */
    public abstract boolean initMessage(T t);

    public VehicleDispatchDto uniteCheck(String vehicleId) {
        if (StrUtil.isEmpty(vehicleId)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_ID_IS_NULL);
        }
        VehicleDispatchDto vehicleInfo = dispatchService.getVehicleInfo(vehicleId);
        if (ObjectUtil.isNotNull(vehicleInfo)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_INFO_NOT_EXIST, vehicleId);
        }
        return vehicleInfo;
    }

    public void initMsgFeedback(VehicleReturnMsgPO returnMsgPO, VehicleMsgBean bean) {
        returnMsgPO.getChannel().writeAndFlush(bean).addListener((ChannelFuture writeAndFlush) -> {
            if (writeAndFlush.isSuccess()) {
                log.error("车辆[{}]: 初始化反馈发送[{}]成功", returnMsgPO.getVehicleId(), bean.getContent());
            } else {
                log.error("车辆[{}]: 初始化反馈发送[{}]异常", returnMsgPO.getVehicleId(), bean.getContent());
            }
        });
    }
}
