package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.req.CanvasToSlamReq;

import java.util.List;

public interface AmrPointService extends IService<AmrPoint> {
    List<AmrPoint> getData(Long mapId);

    RestResponse addFixedPoint(AmrPoint amrFixedPoint);

    RestResponse updateFixedPoint(AmrPoint amrPoint);

    /**
     * 得到充电点列表
     *
     * @return {@link List<AmrPoint>}
     */
    List<AmrPoint> getChargingPointList();

    /**
     * canvas点转slam点
     * @param canvasToSlamReq
     * @return
     */
    RestResponse canvasPointToSlamPoint(CanvasToSlamReq canvasToSlamReq);
}
