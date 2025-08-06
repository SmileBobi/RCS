package com.pinai.rcs.service.impl;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.core.lang.UUID;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.annotation.LogExecTime;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.SubTaskTypeEnum;
import com.pinai.rcs.constant.TaskResponseCode;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.converter.SubtaskDtoConverter;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.db.ChargerQueue;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.dto.PathDto;
import com.pinai.rcs.entity.dto.SubTaskQueryResult;
import com.pinai.rcs.mapper.SubtaskMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.AmrPointRepository;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.service.SubTaskService;
import com.pinai.rcs.service.WarehouseMapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class SubTaskServiceImpl extends ServiceImpl<SubtaskMapper, SubTaskDO> implements SubTaskService {

    @Autowired
    private SubtaskRepository subtaskRepository;

    @Autowired
    private WarehouseMapService warehouseMapService;

    @Autowired
    private AmrPointRepository amrPointRepository;

    @Override
    @LogExecTime(slowTime = 100)
    public List<Coordinate> getPath(String subTaskId, WarehouseMap warehouseMap, Double proportion) {
        //获取路径点集合
        SubTaskDO subTaskDO = subtaskRepository.getSubTaskBySubTaskId(subTaskId);
        if (subTaskDO == null) {
            return Collections.emptyList();
        }
        String pathJson = subTaskDO.getPath();
        List<Coordinate> coordinateList = JSONUtil.toList(pathJson, Coordinate.class);

        return coordinateList;
    }

    @Override
    public List<PathDto> getPathDtos() {
        List<PathDto> pathDtos = null;
        WarehouseMap enableMap = null;
        QueryWrapper<SubTaskDO> enableWrapper = new QueryWrapper();
        enableWrapper.eq("status", TaskStatusEnum.EXECUTION.getStatusCode());
        List<SubTaskDO> subTaskDOS = baseMapper.selectList(enableWrapper);
        if (subTaskDOS.size() > 0) {
            pathDtos = new ArrayList<>();
            enableMap = warehouseMapService.getEnableMap();

            if (enableMap != null) {
                //比例
                Double proportion = enableMap.getHouseLength() / Double.valueOf(enableMap.getLength());

                //真实起始坐标
                Integer houseOriginX = enableMap.getHouseOriginX();
                Integer houseOriginY = enableMap.getHouseOriginY();

                for (SubTaskDO s : subTaskDOS) {
                    String pathJson = s.getPath();
                    List<Coordinate> coordinateList = JSONUtil.toList(pathJson, Coordinate.class);

                    //实际坐标转地图坐标
                    for (Coordinate c : coordinateList) {
                        int mapX = (int) ((c.getX() - houseOriginX) / proportion);
                        int mapY = (int) ((c.getY() - houseOriginY) / proportion);
                        c.setX(mapX);
                        c.setY(mapY);
                    }

                    PathDto pathDto = new PathDto();
                    pathDto.setId(s.getSubtaskId());
                    pathDto.setCoordinateList(coordinateList);

                    pathDtos.add(pathDto);

                }
            } else {
                log.info("该地图未运行或不存在");
            }

        }
        return pathDtos;
    }

    @Override
    public List<SubTaskQueryResult> querySubTasksByTaskId(String taskId) {
        List<SubTaskDO> subTaskDOS = subtaskRepository.querySubTasksByTaskId(taskId);
        List<SubTaskQueryResult> resultList = new ArrayList<>();
        for (SubTaskDO subTaskDO : subTaskDOS) {
            SubTaskQueryResult subTaskQueryResult = SubtaskDtoConverter.INSTANCE.subTaskQueryDoToDto(subTaskDO);
            subTaskQueryResult.setSubTaskTypeDesc(SubTaskTypeEnum.getDescrByType(subTaskDO.getTaskType()));
            subTaskQueryResult.setSubTaskStatusDesc(TaskStatusEnum.getDescByStatus(subTaskDO.getStatus()));
            resultList.add(subTaskQueryResult);
        }
        return resultList;
    }

    @Override
    public SubTaskDO initMoveSubTask(String taskId, String vehicleId, String shelfId, Long origin, Long destination) {
        return initSubTaskDO(taskId, vehicleId, shelfId, origin, destination, SubTaskTypeEnum.MOVE.getType());
    }

    @Override
    public SubTaskDO initLiftSubTask(String taskId, String vehicleId, String shelfId, String shelfQrCode, Long shelfPointId) {
        return initSubTaskDO(taskId, vehicleId, shelfId, shelfPointId, shelfPointId, SubTaskTypeEnum.LIFT.getType());
    }

    @Override
    public SubTaskDO initLayDownSubTask(String taskId, String vehicleId, String shelfId, Long vehiclePointId) {
        return initSubTaskDO(taskId, vehicleId, shelfId, vehiclePointId, vehiclePointId, SubTaskTypeEnum.LAY_DOWN.getType());
    }

    @Override
    public SubTaskDO initChargeSubTask(String taskId, String vehicleId, Long chargePilePointId) {
        return initSubTaskDO(taskId, vehicleId, null, chargePilePointId, chargePilePointId, SubTaskTypeEnum.CHARGE.getType());
    }

    @Override
    public SubTaskDO initStopChargeSubTask(String taskId, String vehicleId, Long vehiclePointId) {
        return initSubTaskDO(taskId, vehicleId, null, vehiclePointId, vehiclePointId, SubTaskTypeEnum.STOP_CHARGE.getType());
    }

    @Override
    public SubTaskDO initAmrMoveSubTask(String taskId, String destinationPointName) {
        // 根据终点名称查询终点信息
        AmrPoint point = amrPointRepository.getPointByPointName(destinationPointName);
        if (point == null) {
            log.error("amr 终点 : {} 不存在", destinationPointName);
            throw new BusinessException(TaskResponseCode.POINT_NOT_EXISTS, destinationPointName);
        }
        SubTaskDO subTaskDO = initSubTaskDO(taskId, null, null, null, point.getId(), SubTaskTypeEnum.MOVE.getType());
        subTaskDO.setDestinationPointName(destinationPointName);
        return subTaskDO;
    }

    /**
     *
     * @param taskId 任务Id
     * @param vehicleId 车辆id
     * @param shelfId 货架Id
     * @param origin 起点
     * @param destination 终点
     * @param subTaskType 子任务类型
     * @return
     */
    private SubTaskDO initSubTaskDO(String taskId, String vehicleId, String shelfId, Long origin, Long destination, String subTaskType) {
        SubTaskDO subTaskDO = new SubTaskDO();
        subTaskDO.setTaskId(taskId);
        subTaskDO.setSubtaskId(UUID.fastUUID().toString(true));
        subTaskDO.setTaskType(subTaskType);
        subTaskDO.setOrigin(origin);
        subTaskDO.setDestination(destination);
        subTaskDO.setVehicleId(vehicleId);
        subTaskDO.setStatus(TaskStatusEnum.PENDING.getStatusCode());
        subTaskDO.setShelfId(shelfId);
        subTaskDO.setCreateTime(new Date());
        return subTaskDO;
    }

    @Override
    public SubTaskDO getInfo(String subTaskId) {
        LambdaQueryWrapper<SubTaskDO> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(SubTaskDO::getSubtaskId, subTaskId);
        return super.getOne(queryWrapper);
    }
}
