package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.WarehouseMapPageQuery;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.req.WarehouseMapUpdateReq;
import com.pinai.rcs.entity.resp.MapQueryResp;

public interface WarehouseMapService extends IService<WarehouseMap> {

    Page<WarehouseMap> pageQueryList(WarehouseMapPageQuery warehouseMapPageQuery);

    /**
     * 页面初始化数据
     * @return
     */
    MapQueryResp initialization(WarehouseMapPageQuery warehouseMapPageQuery);

    /**
     * 获取启用的地图
     * @return
     */
    WarehouseMap getEnableMap();

    /**
     * 根据地图名判断地图是否存在
     * @param name
     * @return
     */
    Boolean isExistByName(String name);

    /**
     * 创建地图
     * @param warehouseMap
     * @return
     */
    RestResponse createMap(WarehouseMap warehouseMap);


    RestResponse updateMap(WarehouseMapUpdateReq wMUReq);
}
