package com.pinai.rcs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.VehicleManufactor;
import com.pinai.rcs.mapper.VehicleManufactorMapper;
import com.pinai.rcs.service.VehicleManufactorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VehicleManufactorServiceImpl extends ServiceImpl<VehicleManufactorMapper, VehicleManufactor> implements VehicleManufactorService {
}
