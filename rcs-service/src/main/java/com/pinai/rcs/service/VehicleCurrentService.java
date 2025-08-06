package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.page.VehiclePageQuery;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.netty.reply.VehicleHeartbeatFeedback;

import java.util.List;

public interface VehicleCurrentService extends IService<VehicleCurrent> {

    /**
     * 得到车辆当前的信息
     *
     * @param vehicleId 车辆标识
     * @return {@link VehicleCurrent}
     */
    VehicleCurrent getVehicleCurrentInfo(String vehicleId);

    /**
     * 得到车辆列表页面
     *
     * @param pageQuery 页面查询
     * @return {@link Page<VehicleCurrent>}
     */
    Page<VehicleCurrent> getVehiclePageList(VehiclePageQuery pageQuery);


    /**
     * 设置车辆当前信息
     *
     * @param current 当前的
     */
    void setVehicleCurrentInfo(VehicleCurrent current);


    /**
     * 待充电车辆的实时数据
     *
     * @return
     */
    List<VehicleCurrent> getVehicleCurrentChargerList(List<String> vehicleIds);

    /**
     * 删除所有小车的实时信息
     *
     * @return boolean
     */
    void delVehicleCurrentInfo();

}
