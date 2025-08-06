package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.dto.PathDto;
import com.pinai.rcs.entity.dto.SubTaskQueryResult;
import com.pinai.rcs.netty.reply.Coordinate;

import java.util.ArrayList;
import java.util.List;

public interface SubTaskService {

    List<SubTaskQueryResult> querySubTasksByTaskId(String taskId);

    /**
     * 初始化移动子任务
     *
     * @param taskId      任务ID
     * @param vehicleId   车辆ID
     * @param shelfCode   货架ID
     * @param origin      起点
     * @param destination 终点
     * @return
     */
    SubTaskDO initMoveSubTask(String taskId, String vehicleId, String shelfCode, Long origin, Long destination);

    SubTaskDO initLiftSubTask(String taskId, String vehicleId, String shelfCode, String shelfQrCode, Long shelfPointId);

    SubTaskDO initLayDownSubTask(String taskId, String vehicleId, String shelfCode, Long vehiclePointId);

    SubTaskDO initChargeSubTask(String taskId, String vehicleId, Long chargePilePointId);

    SubTaskDO initStopChargeSubTask(String taskId, String vehicleId, Long vehiclePointId);

    SubTaskDO initAmrMoveSubTask(String taskId, String destinationPointName);

    /**
     * 通过子任务id获取路径详情
     * @param subTaskId 子任务id
     * @param warehouseMap 地图数据
     * @param proportion 坐标比例
     * @return
     */
    List<Coordinate> getPath(String subTaskId, WarehouseMap warehouseMap, Double proportion);

    /**
     * 查询所有运行中的子任务的路径
     * @return
     */
    List<PathDto> getPathDtos();

    /**
     * 查询子任务信息
     * @param subTaskId
     * @return
     */
    SubTaskDO getInfo(String subTaskId);
}
