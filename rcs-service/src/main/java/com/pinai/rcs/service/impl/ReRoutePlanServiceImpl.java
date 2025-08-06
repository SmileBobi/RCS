package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.entity.dto.RoutePlanInput;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.repository.TaskRepository;
import com.pinai.rcs.repository.VehicleCurrentRepository;
import com.pinai.rcs.repository.VehicleRepository;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.ReRoutePlanService;
import com.pinai.rcs.service.RoutePlanService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ReRoutePlanServiceImpl implements ReRoutePlanService {


    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private VehicleCurrentRepository vehicleCurrentRepository;
    @Autowired
    private PointService pointService;
    @Autowired
    private RoutePlanService routePlanService;
    @Autowired
    private VehicleOperationService vehicleOperationService;
    @Autowired
    private VehicleRepository vehicleRepository;

    @Override
    public boolean reroutePlan(String vehicleId) {
        // 获取车辆任务
        Vehicle vehicle = vehicleRepository.getVehicleByVehicleId(vehicleId);
        // 获取车辆子任务
        SubTaskDO subTask = subtaskRepository.getSubTaskBySubTaskId(vehicle.getSubTaskId());
        if (subTask == null) {
            log.error("车辆[ {} ]重新路径规划失败，未找到子任务，车辆信息[ {} ]", vehicleId, vehicle);
            return false;
        }
        // 判断任务状态
        if (!TaskStatusEnum.RE_ROUTE_PLAN.getStatusCode().equals(subTask.getStatus())) {
            log.error("车辆[ {} ]重新路径规划失败，子任务状态非重新路径规划中，子任务信息[ {} ]", vehicleId, subTask);
            return false;
        }
        // 小车点坐标
        VehicleCurrent vehicleCurrentInfo = vehicleCurrentRepository.getVehicleCurrentInfoById(vehicleId);
        PointDO vehiclePoint = pointService.getPointByVehicle(vehicleCurrentInfo.getX(), vehicleCurrentInfo.getY(), vehicleCurrentInfo.getAngle());
        // 获取路径
        RoutePlanInput routePlanInput = RoutePlanInput.builder()
                .srcPointId(vehiclePoint.getId())
                .desPointId(subTask.getDestination())
                .mapId(vehiclePoint.getMapId())
                .vehicleId(vehicleId)
                .underShelf(StrUtil.isNotBlank(subTask.getShelfId()))
                .build();
        List<Coordinate> path = routePlanService.reRoutePlan(routePlanInput);
        // 如果规划路径失败，则用之前的路径
        List<Coordinate> oldPath = JSONUtil.toList(subTask.getPath(), Coordinate.class);
        if (CollectionUtil.isEmpty(path)) {
            path.addAll(oldPath);
        } else {
            vehicleOperationService.route(path, vehicleId);
        }
        // 增加
        subTask.addReroutePoint(new Coordinate(vehiclePoint.getHouseX(), vehiclePoint.getHouseY()));
        // 修改子任务
        subTask.setOrigin(vehiclePoint.getId());
        subTask.setPath(JSONUtil.toJsonStr(path));
        subTask.setStatus(TaskStatusEnum.EXECUTION.getStatusCode());
        subtaskRepository.updateById(subTask);
        return true;
    }
}
