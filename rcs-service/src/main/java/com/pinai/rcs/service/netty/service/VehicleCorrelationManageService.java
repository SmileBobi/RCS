package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.ChargerMapInfoDto;
import com.pinai.rcs.netty.reply.VehicleLocationQrCode;

import java.util.List;

/**
 * 车辆相关管理服务
 *
 * @author pinai
 * @date 2021/06/30
 */
public interface VehicleCorrelationManageService {
    /**
     * 得到当前车辆实时信息
     *
     * @param vehicleId 车辆标识
     * @return {@link VehicleCurrent}
     */
    VehicleCurrent getVehicleCurrent(String vehicleId);


    /**
     * 设置车辆当前的实时信息
     *
     * @param vehicleCurrent 车辆当前的
     * @return boolean
     */
    boolean setVehicleCurrent(VehicleCurrent vehicleCurrent);

    /**
     * 得到车辆信息
     *
     * @param vehicleId 车辆标识
     * @return {@link Vehicle}
     */
    Vehicle getVehicleInfo(String vehicleId);

    /**
     * 检验车辆架子：托举盘是否复位、高度、是否还顶升架子
     *
     * @param vehicleId
     * @return
     */
    boolean checkVehicleShelf(String vehicleId);

    /**
     * 通过二维码获得点
     *
     * @param qrCode 二维码
     * @return {@link PointDO}
     */
    VehicleLocationQrCode getPointByQrCode(String qrCode);

    /**
     * 更新货架位置
     *
     * @param houseX      housex
     * @param houseY      housey
     * @param shelfQrcode 货架qrcode
     * @return boolean
     */
    boolean updateShelfLocation(int houseX, int houseY, String shelfQrcode);

    /**
     * 通过二维码获得架子
     *
     * @param qrCode 二维码
     * @return {@link Shelf}
     */
    Shelf getShelfByQrCode(String qrCode);

    /**
     * 根据货架二维码序列号修改货架状态
     *
     * @param qrCode 二维码
     * @return boolean
     */
    boolean updateShelfState(String qrCode, String state);

    /**
     * 验证货架是否
     *
     * @param houseX      housex
     * @param houseY      housey
     * @param shelfQrcode 货架qrcode
     * @return boolean
     */
    boolean verifyShelf(int houseX, int houseY, String shelfQrcode);


    /**
     * 获取amr地图充电器点
     *
     * @return {@link List<ChargerMapInfoDto>}
     */
    List<ChargerMapInfoDto> getAmrMapChargerPoint();

    /**
     * 得到agv充电器点地图
     *
     * @return {@link List<ChargerMapInfoDto>}
     */
    List<ChargerMapInfoDto> getAgvMapChargerPoint();
}
