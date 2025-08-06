package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.PointDO;

import java.util.List;

public interface PointRepository {


    List<PointDO> getPoints(Long mapId);

    PointDO getPointById(Long pointId);

    PointDO getPointByHouseInfo(Long mapId, Integer houseX, Integer houseY);

    List<PointDO> getPointsByType(Long mapId, String pointType);

}
