package com.pinai.rcs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.VehicleModel;
import com.pinai.rcs.entity.dto.VehicleModelDto;
import com.pinai.rcs.mapper.VehicleModelMapper;
import com.pinai.rcs.service.VehicleModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class VehicleModelServiceImpl extends ServiceImpl<VehicleModelMapper, VehicleModel> implements VehicleModelService {

    @Override
    public List<VehicleModelDto> getModelList() {
        List<VehicleModelDto> modelList = baseMapper.getModelList();
        return modelList;
    }

}
