package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.page.VehiclePageQuery;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.dto.VehicleNumDto;

import java.util.List;

public interface VehicleService extends IService<Vehicle> {
    /**
     * 查询最大车辆id
     *
     * @return {@link String}
     */
    String queryMaxVehicleId();

    /**
     * 页面查询列表
     *
     * @param pageQuery 页面查询
     * @return {@link Page<Vehicle>}
     */
    Page<Vehicle> pageQueryList(VehiclePageQuery pageQuery);

    /**
     * 设置车辆信息
     *
     * @param vehicle 车辆
     * @return boolean
     */
    boolean setVehicleInfo(Vehicle vehicle);

    /**
     * 得到车辆信息
     *
     * @param vehicleId 车辆标识
     * @return {@link Vehicle}
     */
    Vehicle getVehicleInfo(String vehicleId);


    /**
     * 更新车辆状态
     *
     * @param vehicleId 车辆标识
     * @param state     状态
     * @return boolean
     */
    boolean updateVehicleState(String vehicleId, String state);

    /**
     * 更新车辆状态错误
     *
     * @param vehicleId 车辆标识
     * @return boolean
     */
    boolean updateVehicleStateError(String vehicleId);

    /**
     * 更新车辆启用状态
     *
     * @param vehicleId   车辆标识
     * @param enableState 启用状态
     * @return int
     */
    int updateEnableVehicleState(String vehicleId, String enableState);

    /**
     * 初始化更新车辆
     *
     * @param vehicleId   车辆标识
     * @param host        IP
     * @param state       状态
     * @param enableState 启用状态
     * @return boolean
     */
    boolean initUpdateVehicle(String vehicleId, String host, String state, String enableState);

    /**
     * 通过车辆id获取状态
     *
     * @param vehicleId 车辆标识
     * @return {@link String}
     */
    String getByVehicleIdState(String vehicleId);

    /**
     * 获取车辆坐标误差
     *
     * @return
     */
    int getDeviation();


    /**
     * 地图监控查询车辆数
     *
     * @return
     */
    VehicleNumDto getVehicleNum(String deviceType, List<String> vehicleState);

    /**
     * 获取需要待充电的车辆:待充电状态、空闲状态
     *
     * @return {@link List<Vehicle>}
     */
    List<Vehicle> getNeedChargeVehicle();

    /**
     * 更新车辆信息
     *
     * @param vehicle 车辆
     * @return boolean
     */
    boolean updateVehicleInfo(Vehicle vehicle);

    /**
     * 检查操作满足条件：修改、删除。
     * true：可操作 false：不可操作
     *
     * @param id
     * @return boolean
     */
    boolean checkOperatingCondition(Long id);

    /**
     * 保存车辆信息
     *
     * @param vehicle 车辆
     * @return boolean
     */
    boolean saveVehicleInfo(Vehicle vehicle);

    /**
     * 删除车辆
     *
     * @param id id
     * @return boolean
     */
    boolean delVehicle(Long id);

    /**
     * 禁用所有车辆
     */
    void deactivateAllVehicles();

    /**
     * 获取车辆标识列表
     * @return
     */
    List<String> getVehicleIdList();
}
