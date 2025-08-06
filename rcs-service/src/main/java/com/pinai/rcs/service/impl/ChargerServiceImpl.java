package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.db.Charger;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.mapper.AgvChargerMapper;
import com.pinai.rcs.service.ChargerService;
import com.pinai.rcs.service.AmrPointService;
import com.pinai.rcs.service.PointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

@Service
public class ChargerServiceImpl extends ServiceImpl<AgvChargerMapper, Charger> implements ChargerService {

    @Autowired
    private PointService pointService;
    @Autowired
    private AmrPointService amrPointService;

    @Override
    public synchronized boolean saveCharger(Charger charger) {
        Integer direction = null;
        if (charger.getDeviceType().equals(DeviceTypeEnum.AGV.getDeviceType())) {
            PointDO point = checkAgvChargerPoint(charger);
            direction = point.getDirection();
        }
        if (charger.getDeviceType().equals(DeviceTypeEnum.AMR.getDeviceType())) {
            AmrPoint point = checkAmrChargerPoint(charger);
            direction = point.getYawAngle().intValue();
        }
        charger.setId(null);
        charger.setChargerId(IdUtil.simpleUUID());
        charger.setState(ChargingStateTypeEnum.SHUTDOWN.getStateType());
        charger.setPointId(charger.getPointId());
        charger.setOrientation(String.valueOf(direction));
        return save(charger);
    }

    private AmrPoint checkAmrChargerPoint(Charger charger) {
        AmrPoint amrPoint = amrPointService.getById(charger.getPointId());
        if (ObjectUtil.isEmpty(amrPoint)) {
            throw new BusinessException(ChargerResponseCode.CHARGER_POINT_NOT_EXIST, charger.getPointId());
        }
        if (!(amrPoint.getType().equals(PointTypeEnum.AMR_CHARGE.getType()))) {
            throw new BusinessException(ChargerResponseCode.POINT_NOT_CHARGER_POINT, amrPoint.getId());
        }
        Charger chargerResult = getChargerByMapPoint(amrPoint.getMapId(), amrPoint.getId(), DeviceTypeEnum.AMR.getDeviceType());
        if (ObjectUtil.isNotEmpty(chargerResult)) {
            throw new BusinessException(ChargerResponseCode.POINT_EXISTED, amrPoint.getId());
        }
        return amrPoint;
    }

    private PointDO checkAgvChargerPoint(Charger charger) {
        PointDO pointDO = pointService.getById(charger.getPointId());
        if (ObjectUtil.isEmpty(pointDO)) {
            throw new BusinessException(ChargerResponseCode.CHARGER_POINT_NOT_EXIST, charger.getPointId());
        }
        if (!(pointDO.getType().equals(PointTypeEnum.CHARAGE.getType()))) {
            throw new BusinessException(ChargerResponseCode.POINT_NOT_CHARGER_POINT, pointDO.getQrCode());
        }
        Charger chargerResult = getChargerByMapPoint(pointDO.getMapId(), pointDO.getId(), DeviceTypeEnum.AGV.getDeviceType());
        if (ObjectUtil.isNotEmpty(chargerResult)) {
            throw new BusinessException(ChargerResponseCode.POINT_EXISTED, pointDO.getQrCode());
        }
        return pointDO;
    }

    @Override
    public boolean updateCharger(Charger charger) {
        boolean checkResult = checkOperatingCondition(charger.getId());
        if (!checkResult) {
            throw new BusinessException(ChargerResponseCode.CHARGER_IS_NOT_ENABLED);
        }
        LambdaUpdateWrapper<Charger> update = Wrappers.lambdaUpdate();
        update.eq(Charger::getId, charger.getId());
        update.set(Charger::getChargerName, charger.getChargerName());
        update.set(Charger::getSerialNum, charger.getSerialNum());
        update.set(Charger::getModel, charger.getModel());
        update.set(Charger::getState, charger.getState());
        return update(update);
    }

    @Override
    public Queue<String> getMapIdleCharger(Long mapId) {
        LambdaQueryWrapper<Charger> query = Wrappers.lambdaQuery();
        query.eq(Charger::getState, ChargingStateTypeEnum.IDLE.getStateType());
        query.eq(Charger::getMapId, mapId);

        List<Charger> chargers = baseMapper.selectList(query);
        return chargers.stream().map(Charger::getChargerId).collect(Collectors.toCollection(ConcurrentLinkedQueue::new));
    }

    @Override
    public Queue<String> getMapCharger(Long mapId) {
        LambdaQueryWrapper<Charger> query = Wrappers.lambdaQuery();
        query.eq(Charger::getState, ChargingStateTypeEnum.IDLE.getStateType())
                .or()
                .eq(Charger::getState, ChargingStateTypeEnum.AWAIT.getStateType());
        query.eq(Charger::getMapId, mapId);
        List<Charger> chargers = baseMapper.selectList(query);
        return chargers.stream().map(Charger::getChargerId).collect(Collectors.toCollection(ConcurrentLinkedQueue::new));
    }

    @Override
    public Charger getByChargerId(String chargerId) {
        LambdaQueryWrapper<Charger> query = Wrappers.lambdaQuery();
        query.eq(Charger::getChargerId, chargerId);
        return baseMapper.selectOne(query);
    }

    @Override
    public Charger getChargerByMapPoint(Long mapId, Long pointId, String deviceType) {
        LambdaQueryWrapper<Charger> query = Wrappers.lambdaQuery();
        query.eq(Charger::getPointId, pointId);
        query.eq(Charger::getMapId, mapId);
        query.eq(Charger::getDeviceType, deviceType);
        return baseMapper.selectOne(query);
    }

    @Override
    public boolean updateState(Charger charger) {
        LambdaUpdateWrapper<Charger> update = Wrappers.lambdaUpdate();
        update.eq(Charger::getId, charger.getId());
        update.set(Charger::getState, charger.getState());
        return update(update);
    }

    @Override
    public boolean checkOperatingCondition(Long id) {
        LambdaQueryWrapper<Charger> query = Wrappers.lambdaQuery();
        query.eq(Charger::getId, id);
        query.eq(Charger::getState, ChargingStateTypeEnum.WORKING.getStateType())
                .or().eq(Charger::getState, ChargingStateTypeEnum.AWAIT.getStateType());
        List<Charger> list = list(query);
        return CollUtil.isEmpty(list);
    }

    @Override
    public boolean updateChargerStatus(String chargerId, String state) {
        LambdaUpdateWrapper<Charger> lambdaUpdateWrapper = Wrappers.lambdaUpdate();
        lambdaUpdateWrapper.eq(Charger::getChargerId, chargerId);
        lambdaUpdateWrapper.set(Charger::getState, state);
        return update(lambdaUpdateWrapper);
    }
}
