package com.pinai.rcs.service.abstractoperation;

import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.netty.reply.VehicleMsgBean;

/**
 * amr消息处理
 *
 * @author pinai
 * @date 2021/11/26
 */
public class AmrMessageProcessing extends AbstractMessageProcessing<VehicleMsgBean> {

    @Override
    public boolean initMessage(VehicleMsgBean vehicleMsgBean) {
        return false;
    }

}