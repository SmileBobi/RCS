package com.pinai.rcs.constant;


/**
 * ws通信数据类别
 */
public class WSDataType {
    /**
     * 移除的小车ID
     */
    public static final String DELETE_VEHICLE_ID = "deleteVehicleId";

    /**
     * 移动的货架
     */
    public static final String CHANGE_SDD = "changeSdd";

    /**
     * 实时小车信息
     */
    public static final String REALTIME_VEHICLE_DTO = "rvd";

    /**
     * 规划路径信息
     */
    public static final String PATH_DTO = "pathDto";

    /**
     * 更改状态的货架信息
     */
    public static final String UPDATE_SHELF_INFO = "updateShelfInfo";
}
