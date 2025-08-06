package com.pinai.rcs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pinai.rcs.entity.db.VehicleModel;
import com.pinai.rcs.entity.dto.VehicleModelDto;

import java.util.List;

public interface VehicleModelMapper extends BaseMapper<VehicleModel> {
    List<VehicleModelDto> getModelList();
}
