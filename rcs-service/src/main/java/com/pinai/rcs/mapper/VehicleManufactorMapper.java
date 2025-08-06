package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.VehicleManufactor;

public interface VehicleManufactorMapper extends BaseMapper<VehicleManufactor> {

    VehicleManufactor getByVehicleIdManuFactor(String vehicleId);

}
