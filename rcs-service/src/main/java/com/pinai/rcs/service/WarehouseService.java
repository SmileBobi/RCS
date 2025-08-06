package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.Warehouse;

import java.util.List;

public interface WarehouseService extends IService<Warehouse> {

    /**
     * 获取所有仓库
     * @return
     */
    List<Warehouse> getAllWarehouse();
}
