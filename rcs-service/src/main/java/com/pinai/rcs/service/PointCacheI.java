package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.PointDO;

import java.util.List;

public interface PointCacheI {

    List<PointDO> getPoints(Long mapId);

    PointDO getPointById(Long mapId, Long pointId);

    PointDO getPointByCoordinate(Long mapId, Integer houseX, Integer houseY);

    void refresh(Long mapId);

}
