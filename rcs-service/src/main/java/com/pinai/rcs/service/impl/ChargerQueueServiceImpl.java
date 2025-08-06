package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.mapper.ChargerQueueMapper;
import com.pinai.rcs.service.ChargerQueueService;
import com.pinai.rcs.service.ChargerService;
import com.pinai.rcs.service.VehicleCurrentService;
import com.pinai.rcs.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 充电队列服务impl
 *
 * @author pinai
 * @date 2021/11/04
 */
@Service
@Slf4j
public class ChargerQueueServiceImpl extends ServiceImpl<ChargerQueueMapper, ChargerQueue> implements ChargerQueueService {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Autowired
    private ChargerService chargerService;

    @Autowired
    private AgvChargingService agvChargingService;

    @Autowired
    private AmrChargingService amrChargingService;

    @Override
    public List<ChargerQueue> getAwaitChargeAgvVehicle() {
        LambdaQueryWrapper<ChargerQueue> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(ChargerQueue::getDeviceType, DeviceTypeEnum.AGV.getDeviceType());
        queryWrapper.eq(ChargerQueue::getTaskStatus, ChargingQueueEnum.CHARGING_QUEUE_WAIT.getType());
        queryWrapper.isNull(ChargerQueue::getChargerId);
        queryWrapper.orderByAsc(ChargerQueue::getPriority);
        return list(queryWrapper);
    }

    @Override
    public List<ChargerQueue> getVehicleChargingQueueList(String deviceType) {
        LambdaQueryWrapper<ChargerQueue> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(ChargerQueue::getDeviceType, deviceType);
        return list(queryWrapper);
    }

    @Override
    public Page<ChargerQueue> getPageTaskQueue(int pageNo, int pageSize) {
        Page<ChargerQueue> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<ChargerQueue> queue = Wrappers.lambdaQuery();
        queue.orderByAsc(ChargerQueue::getTaskStatus);
        queue.orderByAsc(ChargerQueue::getPriority);
        return page(page, queue);
    }

    @Override
    public boolean updateByVehicleIdStatus(String vehicleId, String status) {
        LambdaUpdateWrapper<ChargerQueue> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ChargerQueue::getVehicleId, vehicleId);
        wrapper.set(ChargerQueue::getTaskStatus, status);
        return update(wrapper);
    }

    @Override
    public boolean chargingQueueBindChargerId(Integer id, String chargerId) {
        LambdaUpdateWrapper<ChargerQueue> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ChargerQueue::getId, id);
        wrapper.set(ChargerQueue::getChargerId, chargerId);
        return update(wrapper);
    }

    @Override
    public ChargerQueue getChargeQueue(String vehicleId) {
        LambdaQueryWrapper<ChargerQueue> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(ChargerQueue::getVehicleId, vehicleId);
        List<ChargerQueue> list = list(queryWrapper);
        if (CollectionUtil.isNotEmpty(list)) {
            return list.stream().sorted(Comparator.comparing(ChargerQueue::getCreateTime).reversed()).findFirst().get();
        }
        return null;
    }

    @Override
    public boolean topChargeTask(Long id) {
        ChargerQueue chargerQueue = getById(id);
        if (ObjectUtil.isNull(chargerQueue)) {
            throw new BusinessException(ChargerResponseCode.QUEUE_INFO_IS_NULL, id);
        }
        if (!chargerQueue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_WAIT.getType())) {
            throw new BusinessException(ChargerResponseCode.QUEUE_STATE_IS_NOT_WAIT, id);
        }
        if (chargerQueue.getIsTop().equals(ChargingQueueEnum.CHARGING_TASK_TOP.getType()) || chargerQueue.getPriority().equals(ChargingQueueEnum.CHARGING_LOW_PRIORITY.getType())) {
            throw new BusinessException(ChargerResponseCode.QUEUE_STATE_IS_TOP, id);
        }
        LambdaUpdateWrapper<ChargerQueue> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ChargerQueue::getId, id);
        wrapper.set(ChargerQueue::getPriority, ChargingQueueEnum.CHARGING_HIGH_PRIORITY);
        wrapper.set(ChargerQueue::getIsTop, ChargingQueueEnum.CHARGING_TASK_TOP);
        return update(wrapper);
    }

    @Override
    public boolean queueStartCharge(String vehicleId) {
        LambdaUpdateWrapper<ChargerQueue> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ChargerQueue::getVehicleId, vehicleId);
        wrapper.set(ChargerQueue::getTaskStatus, ChargingQueueEnum.CHARGING_QUEUE_START.getType());
        wrapper.set(ChargerQueue::getStartTime, DateUtil.now());
        return update(wrapper);
    }

    @Override
    public boolean queueStopCharge(Integer id) {
        LambdaUpdateWrapper<ChargerQueue> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ChargerQueue::getId, id);
        wrapper.set(ChargerQueue::getEndTime, DateUtil.now());
        return update(wrapper);
    }

    @Override
    public boolean updateChargerQueueKwh(Integer id, double kwh) {
        LambdaUpdateWrapper<ChargerQueue> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(ChargerQueue::getId, id);
        wrapper.set(ChargerQueue::getKwh, kwh);
        return update(wrapper);
    }

//    wrapper.set(ChargerQueue::getTaskStatus,ChargingQueueEnum.CHARGING_QUEUE_START.getType());

    @Override
    public void createChargingQueue(ChargerStrategy strategy) {
        //获取启用需要待充电的车辆:待充电状态、空闲状态
        List<Vehicle> needChargeVehicle = vehicleService.getNeedChargeVehicle();
        if (CollUtil.isEmpty(needChargeVehicle)) {
            log.error("当前没有【待充电】【空闲】状态的车辆");
            return;
        }
        //待充电、空闲车辆ID
        List<String> ids = needChargeVehicle.stream().map(Vehicle::getVehicleId).collect(Collectors.toList());
        //获取待充电、空闲车辆的实时信息
        List<VehicleCurrent> vehicles = vehicleCurrentService.getVehicleCurrentChargerList(ids);
        if (CollUtil.isEmpty(vehicles)) {
            log.error("获取待充电的车辆实时信息：[ {} ] 失败！", ids);
            return;
        }
        //根据电量排序
        List<VehicleCurrent> currentList = vehicles.stream().filter(info -> StrUtil.isNotBlank(info.getEnergyLevel())).sorted(Comparator.comparing(VehicleCurrent::getEnergyLevel)).collect(Collectors.toList());
        //新增充电队列
        for (VehicleCurrent vehicleCurrent : currentList) {
            String vehicleId = vehicleCurrent.getVehicleId();
            Vehicle vehicle = vehicleService.getVehicleInfo(vehicleId);
            boolean checkCreateResult = checkCreateChargingQueue(strategy, vehicleCurrent, vehicle);
            if (checkCreateResult) {
                boolean saveResult = createChargingQueue(vehicleCurrent);
                if (saveResult) {
                    log.info("添加车辆[ {} ]充电任务队列成功", vehicleId);
                }
            }
        }
    }

    @Override
    public synchronized boolean createChargingQueue(VehicleCurrent vehicleCurrent) {
        String vehicleId = vehicleCurrent.getVehicleId();
        ChargerQueue chargeQueue = getChargeQueue(vehicleId);
        if (ObjectUtil.isNotEmpty(chargeQueue)) {
            return Boolean.FALSE;
        }
        Double energyLevel = Double.valueOf(vehicleCurrent.getEnergyLevel());
        ChargerQueue queue = ChargerQueue.builder()
                .vehicleId(vehicleId)
                .kwh(energyLevel)
                .deviceType(vehicleCurrent.getDeviceType())
                .createTime(DateUtil.date())
                .build();
        return save(queue);
    }

    /**
     * 检查创建充电队列
     *
     * @param vehicle 车辆
     * @return boolean
     */
    @Override
    public String checkCreateChargingQueue(Vehicle vehicle) {
        if (vehicle.getState().equals(VehicleStateInfo.IDLE) || vehicle.getState().equals(VehicleStateInfo.NEED_CHARGING)) {
            return VehicleResponseCode.VEHICLE_CHECK_CHARGING_SUCCESS.getMessage();
        }
        return VehicleResponseCode.VEHICLE_STATE_IS_NOT_WAING_OR_IDLE.getMessage();
    }

    /**
     * 检查创建充电队列
     *
     * @param strategy       策略
     * @param vehicleCurrent 车辆当前的
     * @param vehicle        车辆
     * @return boolean
     */
    @Override
    public boolean checkCreateChargingQueue(ChargerStrategy strategy, VehicleCurrent vehicleCurrent, Vehicle vehicle) {
        String result = checkCreateChargingQueue(vehicle);
        if (!result.equals(VehicleResponseCode.VEHICLE_CHECK_CHARGING_SUCCESS.getMessage())) {
            log.error("检验创建充电队列异常：[ {} ]", result);
            return Boolean.FALSE;
        }
        int minEqThreshold = strategy.getMinEqThreshold();
        if (Integer.parseInt(vehicleCurrent.getEnergyLevel()) > minEqThreshold) {
            log.error("检验创建充电队列、车辆:[ {} ]电量为：[ {} ] 不低于最低充电阈值[ {} ]", vehicleCurrent.getVehicleId(), vehicleCurrent.getEnergyLevel(), minEqThreshold);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public boolean checkChargingComplete(ChargerStrategy strategy, ChargerQueue queue) {
        if (queue.getStartTime() == null) {
            log.error("充电车辆[{}]开始充电时间为空", queue.getVehicleId());
            return Boolean.FALSE;
        }
        //当前充电任务执行时间/分钟
        long taskTime = DateUtil.between(queue.getStartTime(), DateUtil.date(), DateUnit.MINUTE);
        String vehicleId = queue.getVehicleId();
        //最大阈值上限
        int maxEqThreshold = strategy.getMaxEqThreshold();
        //最大充电市场/分钟
        int maxTimeThreshold = strategy.getMaxTimeThreshold();
        if (!(queue.getKwh() >= maxEqThreshold || taskTime >= maxTimeThreshold)) {
            log.error("车辆  [ {} ] , 不满足充电策略", vehicleId);
            return Boolean.FALSE;
        }
        log.info("小车编号为[ {} ,充电桩编号为 {},实时电量为 {},充电时间为 {}/分钟 ]", queue.getVehicleId(), queue.getChargerId(), queue.getKwh(), taskTime);
        return Boolean.TRUE;
    }

    @Override
    public boolean exitChargingTask(String queueId) {
        ChargerQueue chargerQueue = getById(queueId);
        if (ObjectUtil.isNull(chargerQueue)) {
            throw new BusinessException(ChargerResponseCode.QUEUE_INFO_IS_NULL, queueId);
        }
        if (!chargerQueue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_START.getType())) {
            throw new BusinessException(ChargerResponseCode.QUEUE_STATE_NO_START, queueId);
        }
        Charger charger = chargerService.getByChargerId(chargerQueue.getChargerId());
        if (ObjectUtil.isNull(charger)) {
            throw new BusinessException(ChargerResponseCode.CHARGER_NOT_EXIST, chargerQueue.getChargerId());
        }
        VehicleCurrent vehicleCurrentInfo = vehicleCurrentService.getVehicleCurrentInfo(chargerQueue.getVehicleId());
        if (ObjectUtil.isNull(vehicleCurrentInfo)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_CURRENT_NOT_EXIST, chargerQueue.getVehicleId());
        }
        String deviceType = chargerQueue.getDeviceType();
        if (deviceType.equals(DeviceTypeEnum.AGV.getDeviceType())) {
            return agvChargingService.sendStopChargeTask(vehicleCurrentInfo, charger, chargerQueue);
        }
        if (deviceType.equals(DeviceTypeEnum.AMR.getDeviceType())) {
            return amrChargingService.sendStopChargeTask(vehicleCurrentInfo, charger, chargerQueue);
        }
        return Boolean.TRUE;
    }
}
