package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.entity.dto.UpdateShelfInfo;

public interface WebSocketServer {
    /**
     * 传输AGV监控页面运行中的小车以及货架的数据
     */
    void GetRealTimeData(VehicleCurrent v);

    /**
     * 传输AGV监控页面运行中的小车以及货架的数据
     */
    void GetRealTimeAMRData(VehicleCurrent v);

    /**
     * 判断AGV监控页面是否开始传输数据
     * @return
     */
    Boolean IsMapEnable();

    /**
     * 判断AMR监控页面是否开始传输数据
     * @return
     */
    Boolean IsAMRMapEnable();

    /**
     * 删除AGV监控页面小车
     * @param id
     */
    void GetDeleteVehicle(String id);

    /**
     * 删除AGV监控页面小车
     * @param id
     */
    void GetDeleteAMRVehicle(String id);

    /**
     * 修改货架状态
     * @param updateShelfInfo 货架信息
     */
    void updateShelfInfo(UpdateShelfInfo updateShelfInfo);
}
