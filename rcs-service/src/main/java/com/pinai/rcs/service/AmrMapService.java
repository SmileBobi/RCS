package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.AMRMapPageQuery;
import com.pinai.rcs.common.page.WarehouseMapPageQuery;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.dto.AmrMapChargingPointDto;
import com.pinai.rcs.entity.dto.CanvasToSlamPointInfo;
import com.pinai.rcs.entity.dto.SlamToCanvasPointInfo;
import com.pinai.rcs.entity.req.AmrMapUpdateReq;
import com.pinai.rcs.entity.req.AmrRelocationReq;
import com.pinai.rcs.entity.resp.AMRMapQueryResp;
import com.pinai.rcs.netty.reply.Coordinate;

import java.util.List;

public interface AmrMapService extends IService<AmrMap> {

    /**
     * slam坐标点转canvas坐标点
     *
     * @param
     * @return
     */
    Coordinate slamPointToCanvasPoint(SlamToCanvasPointInfo STCPInfo);

    /**
     * canvas坐标点转slam坐标点
     *
     * @param
     * @return
     */
    Coordinate canvasPointToSlamPoint(CanvasToSlamPointInfo CTSPInfo);

    /**
     * 创建地图
     *
     * @param amrMap
     * @return
     */
    RestResponse createMap(AmrMap amrMap);

    /**
     * 查询地图名是否重复
     *
     * @param name
     * @return
     */
    Boolean isExistByName(String name);

    /**
     * 查询启用中的AMR地图
     *
     * @return
     */
    AmrMap getEnableMap();

    /**
     * 查询启用中的AMR地图
     *
     * @return
     */
    AmrMap getAMREnableMap();

    /**
     * amr地图充电点:级联选择
     *
     * @return {@link List<AmrMapChargingPointDto>}
     */
    List<AmrMapChargingPointDto> amrMapChargingPoint();

    /**
     * amr地图页面初始化
     * @param warehouseMapPageQuery
     * @return
     */
    AMRMapQueryResp initialization(AMRMapPageQuery warehouseMapPageQuery);

    Page<AmrMap> pageQueryList(AMRMapPageQuery warehouseMapPageQuery);

    RestResponse updateMap(AmrMapUpdateReq amrMapUpdateReq);

    RestResponse amrRelocation(AmrRelocationReq amrRelocationReq);
}
