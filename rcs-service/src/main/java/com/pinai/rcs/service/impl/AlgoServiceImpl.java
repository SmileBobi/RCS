package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.converter.AlgConverter;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.AgvTaskAlgDto;
import com.pinai.rcs.entity.dto.AmrSubTaskAlgDto;
import com.pinai.rcs.entity.dto.AmrTaskAlgDto;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.*;
import com.pinai.rcs.service.AlgoService;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.algo.AStarAlgoFibonacci;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AlgoServiceImpl implements AlgoService {

    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private VehicleCurrentRepository vehicleCurrentRepository;
    @Autowired
    private PointService pointService;
    @Autowired
    private PointRepository pointRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private ShelfRepository shelfRepository;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private AmrPointRepository amrPointRepository;

    @Override
    public List<VehicleAlgDto> getIdleVehicles() {
        // 获取所有空闲车辆
        List<Vehicle> idleVehicleList = vehicleRepository.getIdleVehicleList();
        if (CollectionUtil.isEmpty(idleVehicleList)) {
            return Collections.emptyList();
        }
        return getAlgVehicle(idleVehicleList);
    }

    private List<VehicleAlgDto> getAlgVehicle(List<Vehicle> vehicleList) {
        if (CollectionUtil.isEmpty(vehicleList)) {
            return Collections.emptyList();
        }
        List<String> vehicleIds = vehicleList.stream().map(Vehicle::getVehicleId).collect(Collectors.toList());
        List<VehicleCurrent> vehicleCurrentInfos = vehicleCurrentRepository.getVehicleCurrentInfo(vehicleIds);

        List<VehicleAlgDto> vehicleAlgDtos = new ArrayList<>();
        for (Vehicle vehicle : vehicleList) {
            Optional<VehicleCurrent> vehicleCurrentOptional = vehicleCurrentInfos.stream()
                    .filter(vehicleCurrent -> vehicle.getVehicleId().equals(vehicleCurrent.getVehicleId()))
                    .findFirst();
            VehicleCurrent vehicleCurrent = vehicleCurrentOptional.orElse(null);
            VehicleAlgDto vehicleAlgDto = AlgConverter.INSTANCE.vehicleConverter(vehicle, vehicleCurrent);
            vehicleAlgDtos.add(vehicleAlgDto);
            if (!DeviceTypeEnum.AGV.getDeviceType().equals(vehicleAlgDto.getDeviceType())) {
                continue;
            }
            // 根据车辆实时坐标点获取标准坐标点
            PointDO point = pointService.getPointByVehicle(vehicleAlgDto.getX(), vehicleAlgDto.getY(), vehicleAlgDto.getAngle());
            vehicleAlgDto.setPointInfo(point);
            // 如果有子任务的话，获取子任务信息
            if (StrUtil.isNotEmpty(vehicleAlgDto.getSubTaskId())) {
                SubTaskDO subTask = subtaskRepository.getSubTaskBySubTaskId(vehicleAlgDto.getSubTaskId());
                String path = subTask.getPath();
                if (StrUtil.isNotBlank(path)) {
                    vehicleAlgDto.setPath(JSONUtil.toList(path, Coordinate.class));
                }
            }
            // 如果有路径，并且有车辆当前点信息
            if (CollectionUtil.isNotEmpty(vehicleAlgDto.getPath()) && point != null) {
                for (int i = 0; i < vehicleAlgDto.getPath().size(); i++) {
                    Coordinate pathPoint = vehicleAlgDto.getPath().get(i);
                    if (point.getAlgoX().equals(pathPoint.getX()) && point.getAlgoY().equals(pathPoint.getY())) {
                        vehicleAlgDto.setPassCount(i);
                        break;
                    }
                }
                if (vehicleAlgDto.getPassCount()==null){
                    for (int i = 0; i < vehicleAlgDto.getPath().size(); i++) {
                        Coordinate pathPoint = vehicleAlgDto.getPath().get(i);
                        if (point.getHouseX().equals(pathPoint.getX()) && point.getHouseY().equals(pathPoint.getY())) {
                            vehicleAlgDto.setPassCount(i);
                            break;
                        }
                    }
                }
            }
        }
        return vehicleAlgDtos;
    }

    @Override
    public VehicleAlgDto getVehicleInfo(String vehicleId) {
        if (StrUtil.isEmpty(vehicleId)) {
            return null;
        }
        // 获取车辆信息
        Vehicle vehicleInfo = vehicleRepository.getVehicleByVehicleId(vehicleId);
        if (vehicleInfo == null) {
            return null;
        }
        // 获取车辆实时信息
        VehicleCurrent vehicleCurrentInfo = vehicleCurrentRepository.getVehicleCurrentInfoById(vehicleId);
        VehicleAlgDto vehicleAlgDto = AlgConverter.INSTANCE.vehicleConverter(vehicleInfo, vehicleCurrentInfo);
        // 根据车辆实时坐标点或者标准坐标点
        PointDO point = pointService.getPointByVehicle(vehicleAlgDto.getX(), vehicleAlgDto.getY(), vehicleAlgDto.getAngle());
        vehicleAlgDto.setPointInfo(point);
        return vehicleAlgDto;
    }

    @Override
    public List<AgvTaskAlgDto> getPendingAgvTasks() {
        List<TaskDO> pendingAgvTasks = taskRepository.selectPendingTask(DeviceTypeEnum.AGV.getDeviceType());
        // 获取所有货架 ID
        List<String> shelfIdList = pendingAgvTasks.stream().map(TaskDO::getShelfCode).collect(Collectors.toList());
        // 获取所有货架
        List<Shelf> shelfList = shelfRepository.getShelfListByShelfCodes(shelfIdList);
        // list -> map
        Map<String, Shelf> shelfMap = shelfList.stream().collect(Collectors.toMap(Shelf::getShelfCode, (shelf) -> shelf));
        List<AgvTaskAlgDto> agvTaskAlgDtos = new ArrayList<>();
        for (TaskDO pendingAgvTask : pendingAgvTasks) {
            Shelf shelf = shelfMap.get(pendingAgvTask.getShelfCode());
            AgvTaskAlgDto agvTaskAlgDto = AlgConverter.INSTANCE.taskToAlgDto(pendingAgvTask, shelf);
            agvTaskAlgDtos.add(agvTaskAlgDto);
        }
        return agvTaskAlgDtos;
    }

    @Override
    public List<AmrTaskAlgDto> getPendingAmrTasks() {
        List<TaskDO> taskDOS = taskRepository.selectPendingTask(DeviceTypeEnum.AMR.getDeviceType());
        List<AmrTaskAlgDto> amrTaskList = new ArrayList<>();
        for (TaskDO taskDO : taskDOS) {
            AmrTaskAlgDto amrTaskAlgDto = AlgConverter.INSTANCE.amrTaskToAlgDto(taskDO);
            // 设置子任务
            List<SubTaskDO> subTaskDOS = subtaskRepository.querySubTasksByTaskId(amrTaskAlgDto.getTaskId());
            List<AmrSubTaskAlgDto> amrSubTaskAlgDtos = subTaskDOS.stream().map(subTaskDO -> {
                AmrPoint point = amrPointRepository.getPointById(subTaskDO.getDestination());
                if (point == null) {
                    return null;
                }
                AmrSubTaskAlgDto amrSubTaskAlgDto = new AmrSubTaskAlgDto();
                amrSubTaskAlgDto.setDestinationX(point.getX().intValue());
                amrSubTaskAlgDto.setDestinationY(point.getY().intValue());
                return amrSubTaskAlgDto;
            }).collect(Collectors.toList());
            amrTaskAlgDto.setSubTaskAlgDtoList(amrSubTaskAlgDtos);
            amrTaskList.add(amrTaskAlgDto);
        }
        return amrTaskList;
    }

    @Override
    public List<VehicleAlgDto> getAllVehicle() {
        List<Vehicle> vehicleList = vehicleRepository.getEnableVehicleList();
        return getAlgVehicle(vehicleList);
    }

    @Override
    public List<VehicleAlgDto> getAllAgv() {
        List<Vehicle> agvList = vehicleRepository.getAgvList();
        return getAlgVehicle(agvList);
    }
}
