package com.pinai.rcs.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.common.page.VehiclePageQuery;
import com.pinai.rcs.constant.VehicleEnableStateType;
import com.pinai.rcs.constant.VehicleResponseCode;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleStateNumDO;
import com.pinai.rcs.entity.dto.VehicleNumDto;
import com.pinai.rcs.mapper.VehicleMapper;
import com.pinai.rcs.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@Slf4j
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {

    @Resource
    private VehicleMapper vehicleMapper;

    @Override
    public String queryMaxVehicleId() {
        QueryWrapper<Vehicle> queryWrapper = new QueryWrapper();
        queryWrapper.select("max(vehicle_id) as vehicleId");
        Vehicle vehicle = vehicleMapper.selectOne(queryWrapper);
        if (ObjectUtil.isEmpty(vehicle)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_ID_QUERY_ERROR);
        }
        return vehicle.getVehicleId();
    }

    @Override
    public Page<Vehicle> pageQueryList(VehiclePageQuery pageQuery) {
        Page<Vehicle> page = new Page<>(pageQuery.getPage().getPageNo(), pageQuery.getPage().getPageSize());
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(StrUtil.isNotBlank(pageQuery.getVehicleId()), Vehicle::getVehicleId, pageQuery.getVehicleId());
        wrapper.eq(StrUtil.isNotBlank(pageQuery.getState()), Vehicle::getState, pageQuery.getState());
        wrapper.between(pageQuery.getStartTime() != null && pageQuery.getEndTime() != null,
                Vehicle::getCreateTime, pageQuery.getStartTime(), pageQuery.getEndTime());
        return page(page, wrapper);
    }

    @Override
    public boolean setVehicleInfo(Vehicle vehicle) {
        if (vehicle == null) {
            return false;
        }
        return updateById(vehicle);
    }

    @Override
    public Vehicle getVehicleInfo(String vehicleId) {
        QueryWrapper<Vehicle> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(Vehicle::getVehicleId, vehicleId);
        return baseMapper.selectOne(wrapper);
    }


    @Override
    public boolean updateVehicleState(String vehicleId, String state) {
        LambdaUpdateWrapper<Vehicle> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(Vehicle::getVehicleId, vehicleId);
        wrapper.set(Vehicle::getState, state);
        return update(null, wrapper);
    }

    @Override   
    public boolean updateVehicleStateError(String vehicleId) {
        Vehicle vehicleInfo = getVehicleInfo(vehicleId);

        if (vehicleId != null) {
            if (!VehicleStateInfo.ERROR.equals(vehicleInfo.getState()) && !VehicleStateInfo.ONHOOK.equals(vehicleInfo.getState())) {
                vehicleInfo.setState(VehicleStateInfo.ERROR);
                return setVehicleInfo(vehicleInfo);
            }
        }

        return false;
    }

    @Override
    public int updateEnableVehicleState(String vehicleId, String enableState) {
        LambdaUpdateWrapper<Vehicle> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Vehicle::getVehicleId, vehicleId);
        updateWrapper.set(Vehicle::getEnableState, enableState);
        return baseMapper.update(null, updateWrapper);
    }

    @Override
    public boolean initUpdateVehicle(String vehicleId, String vehicleIp, String state, String enableState) {
        if (StrUtil.isBlank(vehicleId) || StrUtil.isBlank(vehicleIp) || StrUtil.isBlank(state) || StrUtil.isBlank(enableState)) {
            return false;
        }
        LambdaUpdateWrapper<Vehicle> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(Vehicle::getVehicleId, vehicleId);
        wrapper.set(Vehicle::getState, state);
        wrapper.set(Vehicle::getVehicleIp, vehicleIp);
        wrapper.set(Vehicle::getEnableState, enableState);
        return update(wrapper);
    }

    @Override
    public int getDeviation() {
        // TODO:配置
        return 80;
    }

    @Override
    public List<Vehicle> getNeedChargeVehicle() {
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Vehicle::getState, VehicleStateInfo.NEED_CHARGING).or().eq(Vehicle::getState, VehicleStateInfo.IDLE);
        wrapper.eq(Vehicle::getEnableState, VehicleEnableStateType.START);
        return list(wrapper);
    }

    @Override
    public VehicleNumDto getVehicleNum(String deviceType, List<String> vehicleState) {
        List<VehicleStateNumDO> vsnd = baseMapper.distinctVehicleStatusNum(deviceType, vehicleState);

        Map<String, Long> resMap = new HashMap<>();
        for (VehicleStateNumDO item : vsnd) {
            if (StrUtil.isNotBlank(item.getState()) && item.getNum() != null) {
                resMap.put(item.getState(), item.getNum());
            }
        }

        Integer executionCar = getNum(MapUtil.getInt(resMap, VehicleStateInfo.EXECUTING));
        Integer freeCar = getNum(MapUtil.getInt(resMap, VehicleStateInfo.IDLE));
        Integer chargeCar = getNum(MapUtil.getInt(resMap, VehicleStateInfo.CHARGING));
        Integer needChargingCar = getNum(MapUtil.getInt(resMap, VehicleStateInfo.NEED_CHARGING));
        Integer maintain = getNum(MapUtil.getInt(resMap, VehicleStateInfo.MAINTAIN));
        Integer needMaintain = getNum(MapUtil.getInt(resMap, VehicleStateInfo.NEED_MAINTAIN));

        Integer total = executionCar + freeCar + chargeCar + needChargingCar + maintain + needMaintain;

        return new VehicleNumDto(
                total,
                executionCar,
                freeCar,
                chargeCar,
                needChargingCar,
                maintain,
                needMaintain
        );
    }

    @Override
    public String getByVehicleIdState(String vehicleId) {
        QueryWrapper<Vehicle> wrapper = new QueryWrapper<>();
        wrapper.select("state");
        wrapper.lambda().eq(Vehicle::getVehicleId, vehicleId);
        return baseMapper.selectOne(wrapper).getState();
    }

    @Override
    public boolean updateVehicleInfo(Vehicle vehicle) {
        boolean checkResult = checkOperatingCondition(vehicle.getId());
        if (!checkResult) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_ENABLE_STATE);
        }
        LambdaUpdateWrapper<Vehicle> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Vehicle::getId, vehicle.getId());
        updateWrapper.set(Vehicle::getState, vehicle.getState());
        updateWrapper.set(Vehicle::getDeviceType, vehicle.getDeviceType());
        updateWrapper.set(Vehicle::getUpdateUser, vehicle.getUpdateUser());
        updateWrapper.set(Vehicle::getUpdateTime, DateUtil.now());
        return update(updateWrapper);
    }

    @Override
    public boolean checkOperatingCondition(Long id) {
        Vehicle vehicleInfo = getById(id);
        if (null == vehicleInfo) {
            return false;
        }
        if (!vehicleInfo.getEnableState().equals(VehicleEnableStateType.STOP)) {
            return false;
        }
        return true;
    }

    @Override
    public synchronized boolean saveVehicleInfo(Vehicle vehicle) {
        String vehicleIdMax = queryMaxVehicleId();
        vehicle.setVehicleId(vehicleIdDealWith(vehicleIdMax));
        vehicle.setState(VehicleStateInfo.IDLE);
        vehicle.setEnableState(VehicleEnableStateType.STOP);
        return save(vehicle);
    }

    @Override
    public boolean delVehicle(Long id) {
        boolean checkResult = checkOperatingCondition(id);
        if (!checkResult) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_ENABLE_STATE);
        }
        return removeById(id);
    }

    @Override
    public void deactivateAllVehicles() {
        LambdaUpdateWrapper<Vehicle> update = Wrappers.lambdaUpdate();
        update.isNotNull(Vehicle::getVehicleId);
        update.set(Vehicle::getEnableState, VehicleEnableStateType.STOP);
        vehicleMapper.update(null, update);
    }

    @Override
    public List<String> getVehicleIdList() {
        QueryWrapper<Vehicle> wrapper = new QueryWrapper<>();
        wrapper.select("vehicle_id");
        List<Vehicle> vehicles = baseMapper.selectList(wrapper);
        if (vehicles.size() <= 0) {
            return null;
        }

        List<String> vehicleIdList = new ArrayList<>();
        for (Vehicle v : vehicles) {
            vehicleIdList.add(v.getVehicleId());
        }

        return vehicleIdList;
    }

    /**
     * 车辆标识处理
     *
     * @param vehicleId 车辆标识
     * @return {@link String}
     */
    private String vehicleIdDealWith(String vehicleId) {
        int id = Integer.parseInt(vehicleId) + 1;
        String prefix = "0000";
        if (String.valueOf(id).length() == 2) {
            prefix = "000";
        }
        if (String.valueOf(id).length() == 3) {
            prefix = "00";
        }
        if (String.valueOf(id).length() == 4) {
            prefix = "0";
        }
        return prefix + id;
    }

    /**
     * 值为null，就赋值0
     *
     * @param num
     * @return
     */
    public Integer getNum(Integer num) {
        return num == null ? 0 : num;
    }
}
