package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleStateNumDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface VehicleMapper extends BaseMapper<Vehicle> {
    List<VehicleStateNumDO> distinctVehicleStatusNum(@Param("deviceType") String deviceType, @Param("vehicleState") List<String> vehicleState);
}
