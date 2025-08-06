package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.google.common.cache.*;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.PointRepository;
import com.pinai.rcs.service.PointCacheI;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Component
@Slf4j
public class PointCacheImpl implements PointCacheI {

    @Autowired
    private PointRepository pointRepository;


    private final LoadingCache<Long, List<PointDO>> pointCache =
            CacheBuilder.newBuilder()
                    .removalListener(new RemovalListener<Long, List<PointDO>>() {
                        @Override
                        public void onRemoval(RemovalNotification<Long, List<PointDO>> notification) {
                            log.warn("点缓存过期");
                            for (PointDO pointDO : notification.getValue()) {
                                CacheKeyEntity cacheKeyEntity1 = new CacheKeyEntity();
                                cacheKeyEntity1.setMapId(pointDO.getMapId());
                                cacheKeyEntity1.setPointId(pointDO.getId());
                                pointDetailCache.invalidate(cacheKeyEntity1);
                                CacheKeyEntity cacheKeyEntity2 = new CacheKeyEntity();
                                cacheKeyEntity2.setMapId(pointDO.getMapId());
                                cacheKeyEntity2.setHouseX(pointDO.getHouseX());
                                cacheKeyEntity2.setHouseY(pointDO.getHouseY());
                                pointDetailCache.invalidate(cacheKeyEntity2);
                                CacheKeyEntity cacheKeyEntity3 = new CacheKeyEntity();
                                cacheKeyEntity3.setMapId(pointDO.getMapId());
                                cacheKeyEntity3.setHouseX(pointDO.getAlgoX());
                                cacheKeyEntity3.setHouseY(pointDO.getAlgoY());
                                pointDetailCache.invalidate(cacheKeyEntity3);
                            }
                        }
                    })
                    .expireAfterAccess(Duration.ofMinutes(5))
                    .build(new CacheLoader<Long, List<PointDO>>() {
                        @Override
                        public List<PointDO> load(Long mapId) {
                            return pointRepository.getPoints(mapId);
                        }
                    });

    private final LoadingCache<CacheKeyEntity, PointDO> pointDetailCache =
            CacheBuilder.newBuilder().expireAfterAccess(Duration.ofHours(8))
                    .build(new CacheLoader<CacheKeyEntity, PointDO>() {
                        @Override
                        public PointDO load(CacheKeyEntity cacheKeyEntity) throws Exception {
                            List<PointDO> allPoints = getPoints(cacheKeyEntity.getMapId());
                            if (CollectionUtil.isEmpty(allPoints)) {
                                return null;
                            }
                            for (PointDO point : allPoints) {
                                if (point.getId().equals(cacheKeyEntity.getPointId())) {
                                    return point;
                                }
                                if (point.getHouseX().equals(cacheKeyEntity.getHouseX())
                                        && point.getHouseY().equals(cacheKeyEntity.getHouseY())) {
                                    return point;
                                }
                                if (point.getAlgoX().equals(cacheKeyEntity.getHouseX())
                                        && point.getAlgoY().equals(cacheKeyEntity.getHouseY())) {
                                    return point;
                                }
                            }
                            if (cacheKeyEntity.getPointId() != null) {
                                return pointRepository.getPointById(cacheKeyEntity.getPointId());
                            } else if (cacheKeyEntity.getHouseX() != null && cacheKeyEntity.getHouseY() != null) {
                                return pointRepository.getPointByHouseInfo(cacheKeyEntity.getMapId(), cacheKeyEntity.getHouseX(), cacheKeyEntity.getHouseY());
                            }
                            return null;
                        }

                    });

    @Override
    public List<PointDO> getPoints(Long mapId) {
        try {
            return pointCache.get(mapId);
        } catch (ExecutionException e) {
            log.error("从缓存获取点信息异常", e);
            return pointRepository.getPoints(mapId);
        }
    }

    @Override
    public PointDO getPointById(Long mapId, Long pointId) {
        CacheKeyEntity cacheKeyEntity = new CacheKeyEntity();
        cacheKeyEntity.setMapId(mapId);
        cacheKeyEntity.setPointId(pointId);
        try {
            return pointDetailCache.get(cacheKeyEntity);
        } catch (ExecutionException e) {
            log.error("从缓存获取点信息异常", e);
            return pointRepository.getPointById(pointId);
        }
    }

    @Override
    public PointDO getPointByCoordinate(Long mapId, Integer houseX, Integer houseY) {
        CacheKeyEntity cacheKeyEntity = new CacheKeyEntity();
        cacheKeyEntity.setMapId(mapId);
        cacheKeyEntity.setHouseX(houseX);
        cacheKeyEntity.setHouseY(houseY);
        try {
            return pointDetailCache.getUnchecked(cacheKeyEntity);
        } catch (Exception e) {
            //log.error("从缓存获取点信息异常", e);
            return pointRepository.getPointByHouseInfo(mapId, houseX, houseY);
        }
    }

    @Override
    public void refresh(Long mapId) {
        pointCache.refresh(mapId);
        List<PointDO> points = getPoints(mapId);
        for (PointDO point : points) {
            CacheKeyEntity cacheKeyEntity1 = new CacheKeyEntity();
            cacheKeyEntity1.setMapId(point.getMapId());
            cacheKeyEntity1.setPointId(point.getId());
            pointDetailCache.put(cacheKeyEntity1, point);
            CacheKeyEntity cacheKeyEntity2 = new CacheKeyEntity();
            cacheKeyEntity2.setMapId(point.getMapId());
            cacheKeyEntity2.setHouseX(point.getHouseX());
            cacheKeyEntity2.setHouseY(point.getHouseY());
            pointDetailCache.put(cacheKeyEntity2, point);
            CacheKeyEntity cacheKeyEntity3 = new CacheKeyEntity();
            cacheKeyEntity3.setMapId(point.getMapId());
            cacheKeyEntity3.setHouseX(point.getAlgoX());
            cacheKeyEntity3.setHouseY(point.getAlgoY());
            pointDetailCache.put(cacheKeyEntity3, point);
        }
    }

    @Data
    class CacheKeyEntity {
        Long mapId;
        Long pointId;
        Integer houseX;
        Integer houseY;
    }

}
