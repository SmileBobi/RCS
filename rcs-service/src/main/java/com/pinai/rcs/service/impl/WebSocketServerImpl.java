package com.pinai.rcs.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.pinai.rcs.common.annotation.LogExecTime;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.converter.ShelfQueryDtoConverter;
import com.pinai.rcs.converter.VehicleCurrentConverter;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.*;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.service.*;
import com.pinai.rcs.websocket.WebSocket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class WebSocketServerImpl implements WebSocketServer {
    @Autowired
    private WarehouseMapService warehouseMapService;

    @Autowired
    private AmrMapService amrMapService;

    @Autowired
    private PointService pointService;

    @Autowired
    private ShelfService shelfService;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private SubTaskService subTaskService;

    @Autowired
    private TaskService taskService;

    //agv
    private static WarehouseMap enableMap = null;//AGV地图
    private static Integer houseLength = null;//当前地图单元格的真实长度
    private static Integer length = null;//x(PX)
    private static Integer houseOriginX = null;//当前地图真实原点坐标x(mm)
    private static Integer houseOriginY = null;//当前地图真实原点坐标y(mm)
    private static Double proportion = null;//比例

    //amr
    private static AmrMap amrEnableMap = null;//AMR地图
    private static SlamToCanvasPointInfo slamToCanvasPointInfo= null;

    private final Map<String, Long> vehicleTimeMap = new HashMap<>();

    private static final int TIME_INTERVAL = 500;

    @Override
    public Boolean IsMapEnable() {
        if(WebSocket.AGVWebSockets.size() > 0){
            enableMap = warehouseMapService.getEnableMap();
            if(enableMap != null){
                houseLength = enableMap.getHouseLength();
                length = enableMap.getLength();
                houseOriginX = enableMap.getHouseOriginX();
                houseOriginY = enableMap.getHouseOriginY();
                proportion = houseLength/ Double.valueOf(length);
                return true;
            }
        }

        return false;
    }

    @Override
    public Boolean IsAMRMapEnable() {
        if(WebSocket.AMRWebSockets.size() > 0){
            amrEnableMap = amrMapService.getAMREnableMap();
            if(amrEnableMap != null){
                slamToCanvasPointInfo = new SlamToCanvasPointInfo();
                slamToCanvasPointInfo.setProportion(amrEnableMap.getHouseWidth()/ Double.valueOf(amrEnableMap.getLength()));
                slamToCanvasPointInfo.setOriginActualX(amrEnableMap.getActualX());
                slamToCanvasPointInfo.setOriginActualY(amrEnableMap.getActualY());
                slamToCanvasPointInfo.setOriginSlamX(amrEnableMap.getSlamX());
                slamToCanvasPointInfo.setOriginSlamY(amrEnableMap.getSlamY());
                return true;
            }
        }
        return false;
    }

    @Override
    public void updateShelfInfo(UpdateShelfInfo updateShelfInfo) {
        Map<String,Object> result = new HashMap<>();
        result.put(WSDataType.UPDATE_SHELF_INFO,updateShelfInfo);
        String alarmToString = JSON.toJSONString(result);
        WebSocket.sendAllMessage(VehicleType.AGV,alarmToString);
    }

    @Override
    public void GetDeleteVehicle(String id) {
        Map<String,Object> result = new HashMap<>();
        result.put(WSDataType.DELETE_VEHICLE_ID,id);
        String alarmToString = JSON.toJSONString(result);
        WebSocket.sendAllMessage(VehicleType.AGV,alarmToString);
    }


    @Override
    public void GetDeleteAMRVehicle(String id) {
        Map<String,Object> result = new HashMap<>();
        result.put(WSDataType.DELETE_VEHICLE_ID,id);
        String alarmToString = JSON.toJSONString(result);
        WebSocket.sendAllMessage(VehicleType.AMR,alarmToString);
    }

    @Override
    @LogExecTime
    public void GetRealTimeData(VehicleCurrent v){
        if(v !=null && enableMap != null){
            long curTime = System.currentTimeMillis();
            if (vehicleTimeMap.containsKey(v.getVehicleId())) {
                if (curTime - vehicleTimeMap.get(v.getVehicleId()) < TIME_INTERVAL) {
                    return;
                }
            }
            vehicleTimeMap.put(v.getVehicleId(), curTime);
            
            String STId = null;
            String taskId = null;
            ShelfDrawDto sdd = null;//位置变化的货架
            RealTimeVehicleDto realTimeVehicleDto = null;//位置变化的小车

            Integer houseX = v.getX();
            Integer houseY = v.getY();
            Integer angle = v.getAngle();
            Map<String,Object> result = new HashMap<>();

            //log.info("前端心跳：[x:{},y:{}]",houseX,houseY);

            //获取小车当前所在单元格数据
            Double pointX = (houseX-houseOriginX) / proportion;
            pointX = pointX > 0 ? pointX : 0;
            Double pointY = (houseY-houseOriginY) / proportion;
            pointY = pointY > 0 ? pointY : 0;
            PointDO pointDO = pointService.getPointByVehicle(houseX, houseY, angle);
            Coordinate vehicleMapPoint = new Coordinate(pointDO.getX(), pointDO.getY());

            //log.info("标准位置前小车位置：[x:{},y:{}]",pointX,pointY);

            VehicleDirectionEnum vehicleDirectionEnum = VehicleDirectionEnum.judgeDirection(angle);

            if(vehicleDirectionEnum == null){
                log.error("小车方向异常");
            }

            //小车向上或者向下,固定x为单元格的x坐标
            if(VehicleDirectionEnum.VERTICAL.getDirectionType().equals(vehicleDirectionEnum.getDirectionType())){
                vehicleMapPoint.setY(pointY.intValue());
            }

            //小车向左或者向右,固定y为单元格的y坐标
            if(VehicleDirectionEnum.TRANSVERSE.getDirectionType().equals(vehicleDirectionEnum.getDirectionType())){
                vehicleMapPoint.setX(pointX.intValue());
            }
            
//            //小车向上或者向下,固定x为单元格的x坐标
//            if(VehicleDirectionEnum.up.getDirectionType().equals(angle)
//                    || VehicleDirectionEnum.down.getDirectionType().equals(angle)){
//                vehicleMapPoint.setY(pointY.intValue());
//            }
//
//            //小车向左或者向右,固定y为单元格的y坐标
//            if(VehicleDirectionEnum.right.getDirectionType().equals(angle)
//                    || VehicleDirectionEnum.turn_left_left.getDirectionType().equals(angle)
//                    || VehicleDirectionEnum.turn_right_left.getDirectionType().equals(angle)){
//                vehicleMapPoint.setX(pointX.intValue());
//            }
            //log.info("计算后的小车位置：[x:{},y:{}]",vehicleMapPoint.getX(),vehicleMapPoint.getY());

            //换算成角度
            v.setAngle(angle/100);
            realTimeVehicleDto = VehicleCurrentConverter.INSTANCE.toRTVDto(pointDO, v, vehicleMapPoint);

            //获取当前小车子任务id
            Vehicle vehicle = vehicleService.getVehicleInfo(v.getVehicleId());
            if(vehicle != null){
                STId = vehicle.getSubTaskId();//小车子任务
                taskId = vehicle.getTaskId();//小车主任务
                realTimeVehicleDto.setTaskId(taskId);
                realTimeVehicleDto.setSubTaskId(STId);
                if(!Strings.isNullOrEmpty(taskId)){
                    TaskDO task = taskService.getTaskInfo(taskId);
                    if(task != null){
                        realTimeVehicleDto.setTaskState(task.getStatus());
                    }
                }
            }
            result.put(WSDataType.REALTIME_VEHICLE_DTO,realTimeVehicleDto);

            //小车托货架
            if(v.getShelfQrcode() != null){
                Shelf shelf = shelfService.getByQrcode(v.getShelfQrcode());
                sdd = ShelfQueryDtoConverter.INSTANCE.sheifToShelfDrawDto(shelf, pointDO, vehicleMapPoint);
                result.put(WSDataType.CHANGE_SDD,sdd);
            }

            //是否开启路径提示
            if(WebSocket.isShow){
                PathDto pathDto = null;

                if(!Strings.isNullOrEmpty(STId)){
                    //小车当前坐标点的信息
//                    PointDO pointByVehicle = pointService.getPointByVehicle(houseX, houseY, angle);

                    if(pointDO!=null){
                        //获取实际路径数据
                        List<Coordinate> path = subTaskService.getPath(STId, enableMap, proportion);
                        int delIndex = 0;
                        for (int i = 0;i < path.size();i++) {
                            if(pointDO.getHouseX() == path.get(i).getX()
                                    && pointDO.getHouseY() == path.get(i).getY()) {
                                delIndex = i;
                            }
                        }
                        for(int i = 0;i < delIndex;i++){
                            path.remove(0);
                        }

                        //实际坐标转地图坐标
                        for (Coordinate c: path) {
                            int mapX = (int) ((c.getX()-houseOriginX)/proportion);
                            int mapY = (int) ((c.getY()-houseOriginY)/proportion);
                            c.setX(mapX);
                            c.setY(mapY);
                        }

                        if(path.size()>0){
                            pathDto = new PathDto();
                            pathDto.setId(v.getVehicleId());
                            pathDto.setSubTaskId(STId);
                            pathDto.setCoordinateList(path);
                        }
                    }
                }
                result.put(WSDataType.PATH_DTO,pathDto);
            }
            String alarmToString = JSON.toJSONString(result);
            WebSocket.sendAllMessage(VehicleType.AGV,alarmToString);
        }
    }

    @Override
    public void GetRealTimeAMRData(VehicleCurrent v) {
        if(v !=null && amrEnableMap != null && slamToCanvasPointInfo != null){
            long curTime = System.currentTimeMillis();
            if (vehicleTimeMap.containsKey(v.getVehicleId())) {
                if (curTime - vehicleTimeMap.get(v.getVehicleId()) < TIME_INTERVAL) {
                    return;
                }
            }
            vehicleTimeMap.put(v.getVehicleId(), curTime);

            String STId = null;
            String taskId = null;
            Map<String,Object> result = new HashMap<>();

            slamToCanvasPointInfo.setSlamX(v.getX());
            slamToCanvasPointInfo.setSlamY(v.getY());
            Coordinate coordinate = amrMapService.slamPointToCanvasPoint(slamToCanvasPointInfo);
            RealTimeAMRVehicleDto realTimeAMRVehicleDto = VehicleCurrentConverter.INSTANCE.toAMRDto(v, coordinate);
            //获取当前小车子任务id
            Vehicle vehicle = vehicleService.getVehicleInfo(v.getVehicleId());
            if(vehicle != null){
                STId = vehicle.getSubTaskId();//小车子任务
                taskId = vehicle.getTaskId();//小车主任务
                realTimeAMRVehicleDto.setTaskId(taskId);
                realTimeAMRVehicleDto.setSubTaskId(STId);
                if(!Strings.isNullOrEmpty(taskId)){
                    TaskDO task = taskService.getTaskInfo(taskId);
                    if(task != null){
                        realTimeAMRVehicleDto.setTaskState(task.getStatus());
                    }
                }
            }
            result.put(WSDataType.REALTIME_VEHICLE_DTO,realTimeAMRVehicleDto);
            String alarmToString = JSON.toJSONString(result);
            WebSocket.sendAllMessage(VehicleType.AMR,alarmToString);
        }
    }
}
