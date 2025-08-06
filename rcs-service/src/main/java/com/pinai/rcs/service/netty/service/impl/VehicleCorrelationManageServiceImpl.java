package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.ChargerMapInfoDto;
import com.pinai.rcs.entity.dto.ChargerPointInfoDto;
import com.pinai.rcs.mapper.WarehouseMapMapper;
import com.pinai.rcs.netty.reply.VehicleLocationQrCode;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.netty.service.VehicleCorrelationManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class VehicleCorrelationManageServiceImpl implements VehicleCorrelationManageService {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private PointService pointService;

    @Autowired
    private ShelfService shelfService;

    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Resource
    private WarehouseMapMapper warehouseMapMapper;

    @Autowired
    private AmrPointService amrPointService;

    @Autowired
    private AmrMapService amrMapService;

    @Override
    public VehicleCurrent getVehicleCurrent(String vehicleId) {
        if (StrUtil.isBlank(vehicleId)) {
            return null;
        }
        return vehicleCurrentService.getById(vehicleId);
    }

    @Override
    public boolean setVehicleCurrent(VehicleCurrent vehicleCurrent) {
        VehicleCurrent current = vehicleCurrentService.getById(vehicleCurrent.getVehicleId());
        if (ObjectUtil.isEmpty(vehicleCurrent)) {
            vehicleCurrentService.save(current);
        }
        return vehicleCurrentService.updateById(vehicleCurrent);
    }

    @Override
    public Vehicle getVehicleInfo(String vehicleId) {
        if (StrUtil.isBlank(vehicleId)) {
            return null;
        }
        QueryWrapper<Vehicle> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(Vehicle::getVehicleId, vehicleId);
        return vehicleService.getOne(wrapper);
    }

    @Override
    public boolean checkVehicleShelf(String vehicleId) {
        return !StrUtil.isBlank(vehicleId);
        //TODO:检验车架问题
        //VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);
        //VehicleCurrent current = vehicleCurrentService.getById(vehicleId);
        //if (current == null || vehicleTask == null) {
        //    return false;
        //}
        //if (StrUtil.isBlank(current.getShelfId())) {
        //    return true;
        //}
    }

    @Override
    public VehicleLocationQrCode getPointByQrCode(String qrCode) {
        LambdaQueryWrapper<PointDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PointDO::getQrCode, qrCode);
        PointDO pointDO = pointService.getOne(wrapper);
        if (pointDO != null) {
            VehicleLocationQrCode vehicleLocationQrCode = new VehicleLocationQrCode();
            vehicleLocationQrCode.setX(pointDO.getHouseX());
            vehicleLocationQrCode.setY(pointDO.getHouseY());
            return vehicleLocationQrCode;
        }
        return null;
    }

    /**
     * 更新货架位置
     * @param x
     * @param y
     * @param shelfQrcode 货架qrcode
     * @return
     */
    @Override
    public boolean updateShelfLocation(int x, int y, String shelfQrcode) {
        log.info("更新货架信息x={},y={},shelfQrcode={}",x, y, shelfQrcode);
        if (x == 0 || y == 0 || StrUtil.isBlank(shelfQrcode)) {
            log.error("更新货架位置参数出错 err-> x:{},y:{},shelfQrcode:{}", x, y, shelfQrcode);
            return false;
        }
        Shelf shelf = getShelf(shelfQrcode);
        if (shelf == null) {
            log.error("更新货架位置:货架信息为空");
            return false;
        }
        PointDO pointDO = pointService.getPointWithinUncertainty(x, y);
        if (pointDO == null) {
            log.error("更新货架位置:点位信息为空");
            return false;
        }
        shelf.setX(x);
        shelf.setY(y);
        shelf.setPointId(pointDO.getId());
        return shelfService.updateById(shelf);
    }

    @Override
    public Shelf getShelfByQrCode(String qrCode) {
        return getShelf(qrCode);
    }

    @Override
    public boolean updateShelfState(String qrCode, String state) {
        LambdaUpdateWrapper<Shelf> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Shelf::getQrCode, qrCode);
        updateWrapper.set(StrUtil.isNotBlank(state), Shelf::getState, state);
        return shelfService.update(updateWrapper);
    }

    private Shelf getShelf(String shelfQrcode) {
        LambdaQueryWrapper<Shelf> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Shelf::getQrCode, shelfQrcode);
        return shelfService.getOne(wrapper);
    }

    @Override
    public boolean verifyShelf(int x, int y, String shelfQrcode) {
        if (x == 0 || y == 0 || StrUtil.isBlank(shelfQrcode)) {
            log.info("verifyShelf Parameter err-> x:{},y:{},shelfQrcode:{}", x, y, shelfQrcode);
            return false;
        }
        //PointDO pointDO = pointService.getPointWithinUncertainty(x, y);
        //if (null == pointDO) {
        //    return false;
        //}
        Shelf shelf = getShelf(shelfQrcode);
        log.info("货架二维码：{}， 查询到的数据：{}", shelfQrcode, shelf);
        if (shelf == null) {
            return false;
        }
         return shelf.getX() != 0 && shelf.getY() != 0 && x == shelf.getX() && y == shelf.getY();
    }

    @Override
    public List<ChargerMapInfoDto> getAmrMapChargerPoint() {
        List<AmrMap> amrMaps = amrMapService.list();
        List<AmrPoint> allAmrPoints = amrPointService.getChargingPointList();
        List<ChargerMapInfoDto> mapInfoList = new ArrayList<>();
        amrMaps.forEach(map -> {
            List<ChargerPointInfoDto> pointInfoList = new ArrayList<>();
            allAmrPoints.stream().filter(point -> map.getId().equals(point.getMapId())).forEach(pointItem -> pointInfoList.add(ChargerPointInfoDto.builder().id(pointItem.getId()).name(pointItem.getName()).build()));
            ChargerMapInfoDto mapInfoDto = ChargerMapInfoDto.builder().id(map.getId()).name(map.getName()).children(pointInfoList).build();
            mapInfoList.add(mapInfoDto);
        });
        return mapInfoList;
    }

    @Override
    public List<ChargerMapInfoDto> getAgvMapChargerPoint() {
        List<WarehouseMap> warehouseMaps = warehouseMapMapper.selectList(null);
        List<PointDO> chargerPointList = pointService.getChargerPointList();
        List<ChargerMapInfoDto> mapInfoList = new ArrayList<>();
        warehouseMaps.forEach(map -> {
            List<ChargerPointInfoDto> children = new ArrayList<>();
            chargerPointList.stream().filter(pointDO -> pointDO.getMapId().equals(map.getId())).forEach(item -> children.add(ChargerPointInfoDto.builder().id(item.getId()).name(item.getQrCode()).build()));
            ChargerMapInfoDto mapInfoDto = ChargerMapInfoDto.builder().id(map.getId()).name(map.getName()).children(children).build();
            mapInfoList.add(mapInfoDto);
        });
        return mapInfoList;
    }
}
