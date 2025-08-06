package com.pinai.rcs.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.cache.CacheManager;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.AgvTaskReceiveDto;
import com.pinai.rcs.entity.dto.RoutePlanInput;
import com.pinai.rcs.entity.req.AgvTaskReceiveReq;
import com.pinai.rcs.entity.req.RoutePlanReq;
import com.pinai.rcs.mapper.SubtaskMapper;
import com.pinai.rcs.mapper.TaskMapper;
import com.pinai.rcs.mapper.VehicleMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.PointRepository;
import com.pinai.rcs.repository.ShelfRepository;
import com.pinai.rcs.repository.TaskRepository;
import com.pinai.rcs.repository.WarehouseMapRepository;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.RoutePlanService;
import com.pinai.rcs.service.TaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping(value = "/test")
@Api(tags = "测试接口")
@Slf4j
public class TestController {

    @Autowired
    private PointRepository pointRepository;
    @Autowired
    private ShelfRepository shelfRepository;
    @Resource
    private TaskMapper taskMapper;
    @Resource
    private SubtaskMapper subtaskMapper;
    @Resource
    private VehicleMapper vehicleMapper;
    @Autowired
    private TaskService taskService;
    @Autowired
    private CacheManager cacheManager;

    private AtomicInteger atomicInteger = new AtomicInteger(0);

    private final AtomicInteger createTransitTasker = new AtomicInteger(0);

    class CreateTransitTasker implements Task {
        @Override
        public void execute() {
            int andIncrement = createTransitTasker.getAndIncrement();
            if (andIncrement > 0) {
                log.warn("正在创建任务，已暂停当前任务");
                return;
            }
            try {
                WarehouseMap curUsedMap = warehouseMapRepository.getCurUsedMap();
                // 获取所有的点
                List<PointDO> allPoints = pointRepository.getPoints(curUsedMap.getId());
                // 获取所有的货架
                List<Shelf> allShelf = shelfRepository.getAllShelfs();
                // 获取所有待处理和执行中的任务
                List<TaskDO> pendingAndExecutingTaskList = getPendingAndExecutingTaskList();
                // 只保存存储区，并且去掉所有被占用的点
                allPoints.removeIf(point -> {
                    //去除非存储点信息
                    if (!PointTypeEnum.STORAGE.getType().equals(point.getType())) {
                        return true;
                    }
                    //去除被货架占用的位置
                    boolean occupiedByShelf = allShelf.stream().anyMatch(shelf -> point.getId().equals(shelf.getPointId()));
                    if (occupiedByShelf) {
                        return true;
                    }
                    //任务目的地是存储区
                    boolean occupiedByTask = pendingAndExecutingTaskList.stream().anyMatch(task -> task.getDestination().equals(point.getId()));
                    if (occupiedByTask) {
                        return true;
                    }
                    return false;
                });
                // 去除没有位置信息的货架
                allShelf.removeIf(shelf -> ObjectUtil.hasNull(shelf.getPointId(), shelf.getX(), shelf.getY()));
                // 去除所有有任务的货架
                allShelf.removeIf(shelf -> pendingAndExecutingTaskList.stream()
                        .anyMatch(taskDO -> taskDO.getShelfCode().equals(shelf.getShelfCode())));
                List<Shelf> matchShelfList = RandomUtil.randomEleList(allShelf, allPoints.size());
                log.info("创建任务：{}", matchShelfList.size());
                // 创建任务
                for (Shelf shelf : matchShelfList) {
                    if (CollectionUtil.isEmpty(allPoints)) {
                        break;
                    }
                    AgvTaskReceiveDto agvTaskReceiveDto = new AgvTaskReceiveDto();
                    agvTaskReceiveDto.setTaskType(TaskTypeEnum.TRANSIT.getTaskType());
                    agvTaskReceiveDto.setTransferType(TaskTransferTypeEnum.AGV_CAN_LEAVE.getTransferType());
                    agvTaskReceiveDto.setShelfId(shelf.getShelfCode());
                    agvTaskReceiveDto.setDeviceType(DeviceTypeEnum.AGV.getDeviceType());
                    Long destination = RandomUtil.randomEle(allPoints).getId();
                    allPoints.removeIf(point -> point.getId().equals(destination));
                    agvTaskReceiveDto.setDestination(destination);
                    agvTaskReceiveDto.setPriority(TaskPriorityEnum.MIDDLE.getPriority());
                    taskService.receiveAgvTask(agvTaskReceiveDto);
                }
            } catch (Exception e) {
                log.error("创建任务发生异常", e);
            } finally {
                createTransitTasker.set(0);
            }

        }
    }

    private static String SCHEDULE_ID;
    private static final AtomicInteger ATOMIC_INTEGER = new AtomicInteger(0);

    @PostMapping(value = "getCreateTaskScheduleId")
    @ApiOperation(value = "获取创建任务定时器ID")
    public RestResponse<String> getCreateTaskScheduleId() {
        return RestResponse.ok(SCHEDULE_ID);
    }

    @PostMapping(value = "changeCreateTaskTimerStatus")
    @ApiOperation(value = "更改创建任务定时器状态")
    public RestResponse changeCreateTaskTimerStatus() {
        int andIncrement = ATOMIC_INTEGER.getAndIncrement();
        if (andIncrement > 0) {
            return RestResponse.fail("99999999", "在处理中，请勿重复操作");
        }
        if (StrUtil.isEmpty(SCHEDULE_ID)) {
            log.info("执行一次");
            new CreateTransitTasker().execute();
            SCHEDULE_ID = CronUtil.schedule("0 0/10 * * * ?", new CreateTransitTasker());
            CronUtil.start(true);
        } else {
            CronUtil.remove(SCHEDULE_ID);
            CronUtil.stop();
            SCHEDULE_ID = null;
            createTransitTasker.set(0);
        }
        ATOMIC_INTEGER.set(0);
        return RestResponse.OK_VOID;
    }

    private List<TaskDO> getPendingAndExecutingTaskList() {
        LambdaQueryWrapper<TaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(TaskDO::getTaskType, TaskTypeEnum.TRANSIT.getTaskType());
        wrapper.in(TaskDO::getStatus,
                ListUtil.toList(TaskStatusEnum.PENDING.getStatusCode(), TaskStatusEnum.RE_ROUTE_PLAN.getStatusCode(),
                        TaskStatusEnum.PAUSED.getStatusCode(), TaskStatusEnum.EXECUTION.getStatusCode()));
        return taskMapper.selectList(wrapper);
    }

    @Autowired
    private RoutePlanService routePlanService;
    @Autowired
    private WarehouseMapRepository warehouseMapRepository;

    @ApiOperation("移除车辆任务并将车辆还原为空闲状态")
    @GetMapping("removeVehicleTask/{vehicleId}")
    public RestResponse removeVehicleTask(@PathVariable("vehicleId") String vehicleId) {
        LambdaQueryWrapper<TaskDO> taskWrapper = Wrappers.lambdaQuery();
        taskWrapper.eq(TaskDO::getVehicleId, vehicleId);
        taskWrapper.ne(TaskDO::getStatus, TaskStatusEnum.COMPLETED.getStatusCode());
        taskMapper.delete(taskWrapper);

        LambdaQueryWrapper<SubTaskDO> subTaskDOWrapper = Wrappers.lambdaQuery();
        subTaskDOWrapper.eq(SubTaskDO::getVehicleId, vehicleId);
        subTaskDOWrapper.ne(SubTaskDO::getStatus, TaskStatusEnum.COMPLETED.getStatusCode());
        subtaskMapper.delete(subTaskDOWrapper);
        LambdaUpdateWrapper<Vehicle> vehicleUpdateWrapper = Wrappers.lambdaUpdate();
        vehicleUpdateWrapper.eq(Vehicle::getVehicleId, vehicleId);
        vehicleUpdateWrapper.set(Vehicle::getTaskId, null);
        vehicleUpdateWrapper.set(Vehicle::getSubTaskId, null);
        vehicleUpdateWrapper.set(Vehicle::getState, VehicleStateInfo.IDLE);
        vehicleMapper.update(null, vehicleUpdateWrapper);
        String key = CacheKeyPrefixEnum.VEHICLE_TASK.getCacheKey(vehicleId);
        cacheManager.delete(key);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "/routePlan")
    public RestResponse<String> routePlan(@RequestBody RoutePlanReq routePlanReq) {
        RoutePlanInput routePlanInput = RoutePlanInput.builder()
                .mapId(routePlanReq.getMapId())
                .srcPointId(routePlanReq.getSrcPointId())
                .desPointId(routePlanReq.getDesPointId())
                .underShelf(routePlanReq.isUnderShelf())
                .build();
        List<Coordinate> path = routePlanService.routePlan(routePlanInput);

        // 获取所有点
        List<PointDO> allPoints = pointRepository.getPoints(routePlanInput.getMapId());
        // 获取地图
        WarehouseMap map = warehouseMapRepository.getById(routePlanReq.getMapId());

        int columnNum = map.getColumnNumber();
        int lineNum = map.getLineNumber();

        log.info("地图行数：[ {} ]", lineNum);
        log.info("地图列数：[ {} ]", columnNum);
        log.info("规划出的路径[ {} ]", JSONUtil.toJsonStr(path));

        // 建立二维数组
        char[][] pointArray = new char[lineNum][columnNum];
        for (PointDO point : allPoints) {
            Integer mapX = point.getMapX();
            Integer mapY = point.getMapY();
            if (PointTypeEnum.STORAGE.getType().equals(point.getType())) {
                pointArray[mapY][mapX] = '●';
            } else if (PointTypeEnum.CHARAGE.getType().equals(point.getType())) {
                pointArray[mapY][mapX] = '☑';
            } else if (PointTypeEnum.NONE.getType().equals(point.getType())) {
                pointArray[mapY][mapX] = '✖';
            } else if (PointTypeEnum.OBSTACLE.getType().equals(point.getType())) {
                pointArray[mapY][mapX] = '✖';
            } else if (PointTypeEnum.ROAD.getType().equals(point.getType())) {
                pointArray[mapY][mapX] = '□';
            }
        }
        log.info("原地图：");
        log.info("{}", toString(pointArray));

        for (PointDO point : allPoints) {
            Integer mapX = point.getMapX();
            Integer mapY = point.getMapY();
            if (point.getId().equals(routePlanInput.getSrcPointId())) {
                pointArray[mapY][mapX] = '*';
            } else if (point.getId().equals(routePlanInput.getDesPointId())) {
                pointArray[mapY][mapX] = '#';
            }
        }

        for (int i = 0; i < path.size(); i++) {
            Coordinate pathPoint = path.get(i);
            int mapX = getMapX(pathPoint.getX(), map.getHouseLength(), map.getHouseOriginX());
            int mapY = getMapY(pathPoint.getY(), map.getHouseWidth(), map.getHouseOriginY());
            if (i == 0) {
                pointArray[mapY][mapX] = '*';
            } else if (i == path.size() - 1) {
                pointArray[mapY][mapX] = '#';
            } else {
                pointArray[mapY][mapX] = '+';
            }
        }

        log.info("转换后的地图：");
        log.info("{}", toString(pointArray));

        return RestResponse.ok(toString(pointArray));
    }

    private int getMapX(int houseX, int mapHouseLength, int mapOriginX) {
        return (houseX - mapOriginX) / mapHouseLength;
    }

    private int getMapY(int houseY, int mapHouseWidth, int mapOriginY) {
        return (houseY - mapOriginY) / mapHouseWidth;
    }

    private String toString(char[][] chars) {
        StringBuilder sb = new StringBuilder("\n");
        for (int i = 0; i <= chars.length; i++) {
            for (int j = 0; j <= chars[0].length; j++) {
                if (i == 0 && j == 0) {
                    sb.append(' ').append('\t');
                } else if (i == 0 && j > 0) {
                    sb.append(j).append('\t');
                } else if (j == 0) {
                    sb.append(i).append('\t');
                } else if (j > 0) {
                    sb.append(chars[i - 1][j - 1]).append('\t');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    @Autowired
    private PointService pointService;

    @PostMapping(value = "/transPoint")
    public RestResponse<PointDO> transPoint(@RequestBody Coordinate coordinate) {
        PointDO point = pointService.getPointByVehicle(coordinate.getX(), coordinate.getY(), 0);
        return RestResponse.ok(point);
    }

}
