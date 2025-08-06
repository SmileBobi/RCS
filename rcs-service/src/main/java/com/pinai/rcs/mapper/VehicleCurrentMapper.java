package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.VehicleCurrent;
import org.apache.ibatis.annotations.Delete;

public interface VehicleCurrentMapper extends BaseMapper<VehicleCurrent> {
    /**
     * 删除所有车辆当前的信息
     */
    @Delete("DELETE FROM t_vehicle_current WHERE vehicle_id is NOT NULL")
    void delAllVehicleCurrentInfo();

}
