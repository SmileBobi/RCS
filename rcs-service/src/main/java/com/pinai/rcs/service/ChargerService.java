package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.Charger;

import java.util.Queue;

public interface ChargerService extends IService<Charger> {

    /**
     * 保存充电桩
     *
     * @param charger 充电器
     * @return boolean
     */
    boolean saveCharger(Charger charger);

    /**
     * 更新充电桩信息
     *
     * @param charger 充电器
     * @return boolean
     */
    boolean updateCharger(Charger charger);

    /**
     * 查询地图空闲的充电桩
     *
     * @param mapId 地图上标识
     * @return {@link Queue<String>}
     */
    Queue<String> getMapIdleCharger(Long mapId);

    /**
     * 查询地图空闲和待充电充电桩
     * @param mapId
     * @return
     */
    Queue<String> getMapCharger(Long mapId);


    /**
     * 根据充电桩ID获取当前充电桩信息
     *
     * @param chargerId 充电器id
     * @return {@link Charger}
     */
    Charger getByChargerId(String chargerId);

    /**
     * 按地图点获取充电器
     *
     * @param pointId    点id
     * @param mapId      地图上标识
     * @param deviceType 设备类型
     * @return {@link Charger}
     */
    Charger getChargerByMapPoint(Long mapId, Long pointId, String deviceType);

    /**
     * 检查是否满足操作条件
     *
     * @param id id
     * @return boolean
     */
    boolean checkOperatingCondition(Long id);

    /**
     * 更新状态
     *
     * @param charger 充电器
     * @return boolean
     */
    boolean updateState(Charger charger);

    /**
     * 更新充电器状态
     *
     * @param chargerId 充电器id
     * @param state     状态
     * @return boolean
     */
    boolean updateChargerStatus(String chargerId, String state);
}
