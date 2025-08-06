package com.pinai.rcs.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.WarehouseMap;

public interface WarehouseMapRepository extends IService<WarehouseMap> {

    WarehouseMap getCurUsedMap();

}
