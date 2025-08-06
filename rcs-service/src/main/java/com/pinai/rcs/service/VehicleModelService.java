package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.VehicleModel;
import com.pinai.rcs.entity.dto.VehicleModelDto;

import java.util.List;

public interface VehicleModelService extends IService<VehicleModel> {

    List<VehicleModelDto> getModelList();


}
