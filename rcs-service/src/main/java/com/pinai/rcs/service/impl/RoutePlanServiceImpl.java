package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharPool;
import com.pinai.rcs.constant.PointDirectionEnum;
import com.pinai.rcs.constant.PointTypeEnum;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.dto.AlgorithmMapInfo;
import com.pinai.rcs.entity.dto.RoutePlanInput;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.helper.PointHelper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.PointRepository;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.repository.WarehouseMapRepository;
import com.pinai.rcs.service.AlgoService;
import com.pinai.rcs.service.RoutePlanService;
import com.pinai.rcs.service.algo.AStarAlgoFibonacci;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RoutePlanServiceImpl implements RoutePlanService {
    private static final int ALL_DIRECTION = PointDirectionEnum.NORTH.getDirection()
            + PointDirectionEnum.SOUTH.getDirection()
            + PointDirectionEnum.EAST.getDirection()
            + PointDirectionEnum.WEST.getDirection();

    /**
     * 车辆路径剩余数量对其他车辆路径规划影响的最小值
     */
    private static final int NO_EFFECT_MIN_COUNT = 4;

    /**
     * 路径影响权重
     */
    private static final int ROUTE_EFFECT_WEIGHT = 1;

    @Autowired
    private PointRepository pointRepository;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private WarehouseMapRepository warehouseMapRepository;
    @Autowired
    private AlgoService algoService;
    @Value("${rcs.simulate}")
    public boolean simulate;

    private String getPointKey(Integer x, Integer y) {
        return String.valueOf(x) + CharPool.DASHED + String.valueOf(y);
    }

    @Override
    public List<Coordinate> routePlan(RoutePlanInput routePlanInput) {
        return this.routePlan(routePlanInput, false);
    }

    private List<Coordinate> routePlan(RoutePlanInput routePlanInput, boolean reRouteFlag) {
        // 获取地图信息
        WarehouseMap map = warehouseMapRepository.getById(routePlanInput.getMapId());
        // 获取所有点数据
        List<PointDO> points = pointRepository.getPoints(routePlanInput.getMapId());
        // 获取车辆数据
        List<VehicleAlgDto> allVehicle = algoService.getAllVehicle();
        // 转换地图信息
        AlgorithmMapInfo mapInfo = this.initMap(map, routePlanInput.isUnderShelf(), points, allVehicle);
        if (reRouteFlag) {
            Optional<VehicleAlgDto> vehicleOptional = allVehicle.stream().filter(vehicleAlgDto -> vehicleAlgDto.getVehicleId().equals(routePlanInput.getVehicleId())).findFirst();
            if (vehicleOptional.isPresent()) {
                mapInfo = setReRouteWeight(mapInfo, vehicleOptional.get(), allVehicle);
            } else {
                log.warn("重新路径规划车辆未找到，车辆ID：[ {} ]", routePlanInput.getVehicleId());
            }
        }
        // 获取点数据
        Coordinate src = null;
        Coordinate des = null;
        Optional<PointDO> srcPointOptional = points.stream().filter(point -> point.getId().equals(routePlanInput.getSrcPointId())).findFirst();
        if (srcPointOptional.isPresent()) {
            PointDO srcPointDO = srcPointOptional.get();
            src = new Coordinate(srcPointDO.getMapX(), srcPointDO.getMapY());
        }
        Optional<PointDO> desPointOptional = points.stream().filter(point -> point.getId().equals(routePlanInput.getDesPointId())).findFirst();
        if (desPointOptional.isPresent()) {
            PointDO desPointDO = desPointOptional.get();
            des = new Coordinate(desPointDO.getMapX(), desPointDO.getMapY());
        }
        if (src == null || des == null) {
            log.error("路径规划失败，未找到起点或终点信息，起点ID[ {} ], 终点ID[ {} ]", routePlanInput.getSrcPointId(), routePlanInput.getDesPointId());
            return Collections.emptyList();
        }
        // 设置起点和终点权重
        mapInfo.setDefaultWeight(src.getX(), src.getY());
        mapInfo.setDefaultWeight(des.getX(), des.getY());

        List<Coordinate> shortestPath = AStarAlgoFibonacci.getShortestPath(src, des, mapInfo);
        if (CollectionUtil.isEmpty(shortestPath)) {
            log.warn("车辆：[ {} ]规划路径失败，起点：[ {} ]，终点：[ {} ]",
                    routePlanInput.getVehicleId(), routePlanInput.getSrcPointId(), routePlanInput.getDesPointId());
            return Collections.emptyList();
        }
        // 转换为真实坐标
        List<Coordinate> pathRealPoints = new ArrayList<>();
        for (Coordinate point : shortestPath) {
            Integer houseX = getHouseX(point.getX(), map.getHouseOriginX(), map.getHouseLength());
            Integer houseY = getHouseY(point.getY(), map.getHouseOriginY(), map.getHouseWidth());
            if(simulate){
                PointDO pointDO = points.stream().filter(p-> p.getAlgoX().equals(houseX) && p.getAlgoY().equals(houseY)).findFirst().get();
                pathRealPoints.add(new Coordinate(pointDO.getHouseX(), pointDO.getHouseY()));
            }else{
                pathRealPoints.add(new Coordinate(houseX, houseY));
            }
        }
        return pathRealPoints;
    }

    private Integer getHouseX(Integer x, Integer houseOriginX, Integer houseLength) {
        return houseOriginX + x * houseLength;
    }

    private Integer getHouseY(Integer y, Integer houseOriginY, Integer houseWidth) {
        return houseOriginY + y * houseWidth;
    }

    @Override
    public List<Coordinate> reRoutePlan(RoutePlanInput routePlanInput) {
        return routePlan(routePlanInput, true);
    }

    private AlgorithmMapInfo initMap(WarehouseMap map, boolean liftShelf, List<PointDO> points, List<VehicleAlgDto> allVehicle) {
        // 转换地图
        AlgorithmMapInfo mapInfo = new AlgorithmMapInfo(map.getLineNumber(), map.getColumnNumber());
        if (CollectionUtil.isEmpty(points)) {
            return mapInfo;
        }
        // 设置点权重和方向
        for (PointDO point : points) {
            int mapX = point.getMapX();
            int mapY = point.getMapY();
            // 设置方向
            Integer direction = point.getDirection();
            mapInfo.setDir(mapX, mapY, direction);
            // 如果没有托着货架的话，存储区强制改为四个方向
            /*if (!liftShelf && PointTypeEnum.STORAGE.getType().equals(point.getType())) {
                mapInfo.setDir(mapX, mapY, ALL_DIRECTION);
            }*/
            // 设置障碍
            PointTypeEnum pointTypeEnum = PointTypeEnum.getEnumByType(point.getType());
            if (pointTypeEnum == null) {
                mapInfo.setObstacle(mapX, mapY);
            } else {
                switch (pointTypeEnum) {
                    case ROAD:
                    case STORAGE:
                    case CHARAGE:
                        break;
                    default:
                        mapInfo.setObstacle(mapX, mapY);
                        break;
                }
                // 如果托着货架，并且是存储区，则设置为障碍物
                if (liftShelf && PointTypeEnum.STORAGE.equals(pointTypeEnum)) {
                    mapInfo.setObstacle(mapX, mapY);
                }
            }
        }
        // 设置路径权重值
        for (VehicleAlgDto vehicle : allVehicle) {
            if (!VehicleStateInfo.EXECUTING.equals(vehicle.getState())) {
                continue;
            }
            // 路径
            List<Coordinate> path = vehicle.getPath();
            // 车辆当前点
            PointDO vehiclePointInfo = vehicle.getPointInfo();
            if (CollectionUtil.isEmpty(path)) {
                continue;
            }
            if (vehiclePointInfo == null) {
                continue;
            }
            // 计算已经走过了几个点
            Integer passCount = null;
            int pathSize = path.size();
            for (int i = 0; i < pathSize; i++) {
                Coordinate pathPoint = path.get(i);
                if (vehiclePointInfo.getX().equals(pathPoint.getX()) && vehiclePointInfo.getY().equals(pathPoint.getY())) {
                    passCount = i;
                    break;
                }
            }
            // 如果没有找到经过的点数量
            if (passCount == null || passCount > pathSize - NO_EFFECT_MIN_COUNT) {
                continue;
            }

            // 剩余路径增加权重
            for (int i = passCount; i < pathSize; i++) {
                Coordinate pathPoint = path.get(i);
                mapInfo.increWeight(pathPoint.getX(), pathPoint.getY(), ROUTE_EFFECT_WEIGHT);
            }
        }

        return mapInfo;
    }

    /**
     * 设置重新路径规划权重值
     *
     * @param algorithmMapInfo 地图信息
     * @param taskVehicle      需要重新路径规划的车辆
     * @param vehicleList      所有车辆列表
     */
    private AlgorithmMapInfo setReRouteWeight(AlgorithmMapInfo algorithmMapInfo, VehicleAlgDto taskVehicle, List<VehicleAlgDto> vehicleList) {
        if (taskVehicle == null || CollectionUtil.isEmpty(taskVehicle.getPath())) {
            return algorithmMapInfo;
        }
        // 获取下一个点
        // 已经走过了几个点
        Integer passCount = taskVehicle.getPassCount();
        // 如果没有找到经过的点数量
        if (passCount == null) {
            log.warn("车辆[ {} ]不在二维码坐标点上面，车辆信息[ {} ]", taskVehicle.getVehicleId(), taskVehicle);
            return algorithmMapInfo;
        }
        // 获取车辆当前点
        Coordinate vehicleCurrentPoint = taskVehicle.getPath().get(passCount);
        // 获取车辆的下一个点
        Coordinate vehicleNextPoint = taskVehicle.getPath().get(passCount + 1);
        // 获取当前点到下一个点的方向
        int direction = PointHelper.getDirBetweenTwoPoints(vehicleCurrentPoint, vehicleNextPoint);
        algorithmMapInfo.descDir(taskVehicle.getPointInfo().getMapX(), taskVehicle.getPointInfo().getMapY(), direction);
        return algorithmMapInfo;
    }

}
