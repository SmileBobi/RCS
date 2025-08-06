package com.pinai.rcs.constant;

/**
 * 车辆消息路径
 */
public class VehicleMessagePath {
    /**
     * RCS下发指令处理路径
     */
    public final static String DRIVEUNIT_COMMAND = "/command";

    /**
     * AGV反馈指令路径
     */
    public final static String DRIVEUNIT_OPERATION_RESULT = "/operationResult";


    /**
     * 心跳反馈:车体信息
     */
    public final static String DRIVEUNIT_FRAME = "/frame";

    public final static String DRIVEUNIT_CHARGER = "/charging";

}
