package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.AmrPoint;

import java.util.List;

public interface AmrPointRepository {

    /**
     * 通过id获取点
     *
     * @param id id
     * @return {@link AmrPoint}
     */
    AmrPoint getPointById(Long id);

    /**
     * 根据点名称获取点信息
     *
     * @param pointName 点名称
     * @return 点名称
     */
    AmrPoint getPointByPointName(String pointName);

    /**
     * 获取指定AMR类型点的列表
     * @param pointType 点类型 {@link com.pinai.rcs.constant.PointTypeEnum}
     * @return
     */
    List<AmrPoint> listByType(String pointType);

    /**
     * 得到充电桩点列表
     *
     * @return {@link List<AmrPoint>}
     */
    List<AmrPoint> getChargerPointList();

}
