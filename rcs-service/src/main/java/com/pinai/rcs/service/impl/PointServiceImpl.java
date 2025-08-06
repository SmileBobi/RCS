package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.pinai.rcs.common.annotation.LogExecTime;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.constant.CellSetEnum;
import com.pinai.rcs.constant.PointStateEnum;
import com.pinai.rcs.constant.PointTypeEnum;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.req.GetCheckCellReq;
import com.pinai.rcs.entity.req.GetCheckCellResp;
import com.pinai.rcs.entity.req.PointUpdateByCellReq;
import com.pinai.rcs.entity.req.pointInfoReq;
import com.pinai.rcs.helper.PointHelper;
import com.pinai.rcs.mapper.PointMapper;
import com.pinai.rcs.repository.*;
import com.pinai.rcs.service.PointCacheI;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Wrapper;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.pinai.rcs.common.constant.PointConstant.*;

@Service
@Slf4j
public class PointServiceImpl extends ServiceImpl<PointMapper, PointDO> implements PointService {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private PointRepository pointRepository;
    @Autowired
    private VehicleCurrentRepository vehicleCurrentRepository;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private WarehouseMapRepository warehouseMapRepository;
    @Autowired
    private PointCacheI pointCacheI;
    @Autowired
    private AmrPointRepository amrPointRepository;

    @Override
    public RestResponse getCheckCell(GetCheckCellReq getCheckCellReq) {
        Long mapId = getCheckCellReq.getMapId();
        ArrayList<pointInfoReq> pointInfoReqs = getCheckCellReq.getPoints();
        List<PointDO> pointDOList = new ArrayList<>();
        Map<Long,pointInfoReq> map = new LinkedHashMap<>();

        Iterator<pointInfoReq> it = pointInfoReqs.iterator();
        while (it.hasNext()){
            pointInfoReq p = it.next();
            //查询是否有此单元格
            PointDO pointDO = getPointDO(mapId, p.getPointX(), p.getPointY());
            if(pointDO == null){
                break;
            }
            //判断是否重复
            boolean isExist = map.containsKey(pointDO.getId());
            //重复表明同一单元格点了两次，即为取消
            if(isExist){
                //pointDOList删除重复元素
                for(Iterator<PointDO> it2 = pointDOList.iterator(); it2.hasNext();) {
                    if(pointDO.getId().equals(it2.next().getId())) {
                        it2.remove();
                    }
                }

                map.remove(pointDO.getId());
                break;
            }
            //放入map
            pointDOList.add(pointDO);
            map.put(pointDO.getId(),p);
        }

        if(pointDOList.size() > 0){
            List<pointInfoReq> result = new ArrayList<>();
            for(pointInfoReq value : map.values()){
                result.add(value);
            }
            return RestResponse.ok(new GetCheckCellResp(result,pointDOList));
        }

        return RestResponse.ok(null);
    }

    @Override
    public List<PointDO> getList(Long id) {
        LambdaQueryWrapper<PointDO> enableWrapper = new LambdaQueryWrapper();
        enableWrapper.eq(PointDO::getMapId, id);
        return baseMapper.selectList(enableWrapper);
    }

    @Override
    public PointDO getShelfPoint(Long pointId) {
        return baseMapper.selectById(pointId);
    }

    @Override
    public List<PointDO> getPoints(PointUpdateByCellReq pubcr) {
        List<PointDO> points = new ArrayList<>();
        //地图id
        Long mapId = pubcr.getMapId();
        //坐标点
        List<pointInfoReq> pointList = pubcr.getPointList();

        List<String> typeList = pubcr.getTypeList();
        //一级选择类型
        String attribute = typeList.get(0);
        //二级选择类型
        String type = typeList.get(1);

        PointDO pointDo = null;

        //设置单元格类型
        if(CellSetEnum.AGVMAP.getSetType().equals(attribute)
                || CellSetEnum.NOMAP.getSetType().equals(attribute)){
            for (int i = 0; i < pointList.size(); i++) {
                PointDO p = getPointDO(mapId, pointList.get(i).getPointX(), pointList.get(i).getPointY());
                if(p == null){
                    continue;
                }
                Long id = p.getId();
                pointDo = new PointDO();
                pointDo.setId(id);
                //AGV单元格
                if (PointTypeEnum.ROAD.getType().equals(type)) {
                    pointDo.setState(PointStateEnum.FREE.getState());
                    pointDo.setType(type);
                } else if (PointTypeEnum.OBSTACLE.getType().equals(type)) {//障碍区
                    pointDo.setState(PointStateEnum.OBSTACLE.getState());
                    pointDo.setType(type);
                } else if (PointTypeEnum.NONE.getType().equals(type)) {//非地图单元格
                    pointDo.setState(PointStateEnum.OBSTACLE.getState());
                    pointDo.setType(type);
                } else {
                    pointDo.setState(PointStateEnum.OCCUPID.getState());
                    pointDo.setType(type);
                }
                points.add(pointDo);
            }
        }

        //设置单元格方向
        if(CellSetEnum.CELLDIRECTION.getSetType().equals(attribute)){
            for (int i = 0; i < pointList.size(); i++) {
                PointDO p = getPointDO(mapId, pointList.get(i).getPointX(), pointList.get(i).getPointY());
                if(p == null){
                    continue;
                }
                Long id = p.getId();
                pointDo = new PointDO();
                pointDo.setId(id);
                //单元格方向
                pointDo.setDirection(Integer.valueOf(type));
                points.add(pointDo);
            }
        }

        return points;
    }

    @Override
    public PointDO getPointByQrCode(String qrCode) {
        LambdaQueryWrapper<PointDO> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(PointDO::getQrCode, qrCode);
        return getOne(queryWrapper);
    }

    @Override
    public List<PointDO> getChargerPointList() {
        LambdaQueryWrapper<PointDO> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(PointDO::getType, PointTypeEnum.CHARAGE.getType());
        return list(queryWrapper);
    }

    @Override
    public PointDO getPointDO(Long mapId, Double pointX, Double pointY) {
        LambdaQueryWrapper<PointDO> enableWrapper = new LambdaQueryWrapper();
        enableWrapper.eq(PointDO::getMapId, mapId);
        enableWrapper.le(PointDO::getX, pointX);
        enableWrapper.le(PointDO::getY, pointY);
        String sql = "(x+length) >" + pointX + " and (y + width) >" + pointY;
        enableWrapper.apply(sql);
        PointDO pointDO = baseMapper.selectOne(enableWrapper);
        if(pointDO != null){
           return pointDO;
        }
        return null;
    }

    @Override
    @LogExecTime(slowTime = 50)
    public PointDO getPointByVehicle(Integer houseX, Integer houseY, Integer heading) {
        if (ObjectUtil.hasNull(houseX, houseY, heading)) {
            return null;
        }
        // 获取车辆停靠误差
        int deviation = vehicleService.getDeviation();
        WarehouseMap curUsedMap = warehouseMapRepository.getCurUsedMap();
        if (ObjectUtil.isNull(curUsedMap)) {
            return null;
        }
        // 获取所有的点
        List<PointDO> allPoints = pointCacheI.getPoints(curUsedMap.getId());
        // 标准点
        int standardX = NOT_EXITS_COORDS;
        int standardY = NOT_EXITS_COORDS;
        // 获取所有x坐标
        Set<Integer> houseXSet = allPoints.stream().map(PointDO::getHouseX).collect(Collectors.toSet());
        // 获取所有y坐标
        Set<Integer> houseYSet = allPoints.stream().map(PointDO::getHouseY).collect(Collectors.toSet());
        // 根据传入的x坐标，获取其周围的一个或者两个坐标
        List<Integer> xCoords = locatePoint(houseXSet, houseX);
        // 在误差范围内寻找
        for (int i = 0; i < xCoords.size(); i++) {
            if (Math.abs(xCoords.get(i) - houseX) <= deviation) {
                standardX = xCoords.get(i);
                break;
            }
        }
        List<Integer> yCoords = locatePoint(houseYSet, houseY);
        for (int i = 0; i < yCoords.size(); i++) {
            if (Math.abs(yCoords.get(i) - houseY) <= deviation) {
                standardY = yCoords.get(i);
                break;
            }
        }
        // 如果在误差范围内没有找到二维码坐标
        if (standardX == NOT_EXITS_COORDS) {
            if (xCoords.size() == 1) {
                log.error("根据x坐标[ {} ]，y坐标[ {} ]，朝向[ {} ]未找到标准点", houseX, houseY, heading);
                return null;
            }
            if (Math.abs(heading - X_DIRECTION_ORIENTATION) <= ORIENTATION_DEVIATION) {
                // 如果车头朝向正方向
                standardX = xCoords.get(0);
            } else if (Math.abs(heading - X_NEGATIVE_DIRECTION_ORIENTATION) <= ORIENTATION_DEVIATION
                    || Math.abs(heading + X_NEGATIVE_DIRECTION_ORIENTATION) <= ORIENTATION_DEVIATION) {
                // 如果车头朝反方向
                standardX = xCoords.get(1);
            }
        }
        if (standardY == NOT_EXITS_COORDS) {
            if (yCoords.size() == 1) {
                log.error("根据x坐标[ {} ]，y坐标[ {} ]，朝向[ {} ]未找到标准点", houseX, houseY, heading);
                return null;
            }
            if (Math.abs(heading - Y_DIRECTION_ORIENTATION) <= ORIENTATION_DEVIATION) {
                standardY = yCoords.get(0);
            } else if (Math.abs(heading - Y_NEGATIVE_DIRECTION_ORIENTATION) <= ORIENTATION_DEVIATION
                    || Math.abs(heading + Y_NEGATIVE_DIRECTION_ORIENTATION) <= ORIENTATION_DEVIATION) {
                standardY = yCoords.get(0);
            }
        }
        // 如果还没有找到标准点
        if (standardX == NOT_EXITS_COORDS || standardY == NOT_EXITS_COORDS) {
            log.error("根据x坐标[ {} ]，y坐标[ {} ]，朝向[ {} ]未找到标准点", houseX, houseY, heading);
            return null;
        }
        return pointCacheI.getPointByCoordinate(curUsedMap.getId(), standardX, standardY);
    }

    @Override
    public PointDO getPointWithinUncertainty(Integer houseX, Integer houseY) {
        if (ObjectUtil.hasNull(houseX, houseY)) {
            return null;
        }
        // 获取车辆停靠误差
        int deviation = vehicleService.getDeviation();
        WarehouseMap curUsedMap = warehouseMapRepository.getCurUsedMap();
        // 获取所有的点
        List<PointDO> allPoints = pointCacheI.getPoints(curUsedMap.getId());
        // 标准点
        int standardX = NOT_EXITS_COORDS;
        int standardY = NOT_EXITS_COORDS;
        // 获取所有x坐标
        Set<Integer> houseXSet = allPoints.stream().map(PointDO::getHouseX).collect(Collectors.toSet());
        // 获取所有y坐标
        Set<Integer> houseYSet = allPoints.stream().map(PointDO::getHouseY).collect(Collectors.toSet());
        // 根据传入的x坐标，获取其周围的一个或者两个坐标
        List<Integer> xCoords = locatePoint(houseXSet, houseX);
        // 在误差范围内寻找
        for (int i = 0; i < xCoords.size(); i++) {
            if (Math.abs(xCoords.get(i) - houseX) <= deviation) {
                standardX = xCoords.get(i);
                break;
            }
        }
        if (standardX == NOT_EXITS_COORDS) {
            return null;
        }
        List<Integer> yCoords = locatePoint(houseYSet, houseY);
        for (int i = 0; i < yCoords.size(); i++) {
            if (Math.abs(yCoords.get(i) - houseY) <= deviation) {
                standardY = yCoords.get(i);
                break;
            }
        }
        if (standardY == NOT_EXITS_COORDS) {
            return null;
        }
        return pointCacheI.getPointByCoordinate(curUsedMap.getId(), standardX, standardY);
    }

    @Override
    public PointDO getRestPoint(Long pointId) {
        // 获取初始点
        PointDO basePoint = pointRepository.getPointById(pointId);
        // 获取所有存储区
        List<PointDO> storagePoints = pointRepository.getPointsByType(basePoint.getMapId(), PointTypeEnum.STORAGE.getType());
        if (CollectionUtil.isEmpty(storagePoints)) {
            log.error("获取休息点失败，未获取到存储区点");
            return null;
        }
        // 获取所有车辆
        List<VehicleCurrent> allVehicle = vehicleCurrentRepository.getAllVehicle();
        allVehicle.forEach(vehicleCurrent -> {
            if (VehicleStateInfo.EXECUTING.equals(vehicleCurrent.getRobotState())) {
                return;
            }
            PointDO vehiclePoint = this.getPointWithinUncertainty(vehicleCurrent.getX(), vehicleCurrent.getY());
            if (vehiclePoint == null) {
                return;
            }
            // 删除车辆占用的点
            storagePoints.removeIf(storagePoint -> storagePoint.getId().equals(vehiclePoint.getId()));
        });
        // 根据距离排序
        storagePoints.sort((o1, o2) -> {
            // 获取两个点的曼哈顿距离
            int manhattanDistance1 = PointHelper.getManhattanDistance(o1, basePoint);
            int manhattanDistance2 = PointHelper.getManhattanDistance(o2, basePoint);
            return Integer.compare(manhattanDistance1, manhattanDistance2);
        });
        // 依次获取点，判断是否有正在执行的任务占用
        for (PointDO storagePoint : storagePoints) {
            List<SubTaskDO> executionSubTask = subtaskRepository.getExecutionSubTask(storagePoint.getId());
            if (CollectionUtil.isNotEmpty(executionSubTask)) {
                continue;
            }
            // 否则说明当前点没有子任务正在执行，可以选择
            return storagePoint;
        }
        // 最后没有找到的话，随机选择一个
        return RandomUtil.randomEle(storagePoints);
    }

    @Override
    public AmrPoint getAmrRestPoint() {
        List<AmrPoint> amrPoints = amrPointRepository.listByType(PointTypeEnum.AMR_PARKING.getType());
        return RandomUtil.randomEle(amrPoints);
    }

    /**
     * 定位点坐标
     *
     * @param coords 点坐标集合
     * @param coord  点坐标
     * @return 如果点坐标是标准点坐标，则返回一个值，即当前值；如果点坐标非标准点坐标，则返回当前非标准点前后两个坐标值
     */
    private List<Integer> locatePoint(Set<Integer> coords, Integer coord) {
        Integer left = 0;
        Integer right = Integer.MAX_VALUE;
        for (Integer coor : coords) {
            if (coor.equals(coord)) {
                return ListUtil.toList(coord);
            }
            if (NumberUtil.compare(coor, left) > 0 && NumberUtil.compare(coor, coord) < 0) {
                left = coor;
            } else if (NumberUtil.compare(coor, right) < 0 && NumberUtil.compare(coor, coord) > 0) {
                right = coor;
            }
        }
        return ListUtil.toList(left, right);
    }
}
