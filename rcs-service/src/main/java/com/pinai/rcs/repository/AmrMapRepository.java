package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.AmrPoint;

import java.util.List;

public interface AmrMapRepository {

    List<AmrMap> allAmrMap();

    /**
     * 通过地图 ID 获取 Amr 地图
     *
     * @param mapID 地图上标识
     * @return {@link AmrMap}
     */
    AmrMap getAmrMapByMapId(Long mapID);

}
