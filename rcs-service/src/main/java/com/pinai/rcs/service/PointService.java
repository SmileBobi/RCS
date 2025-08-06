package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.req.GetCheckCellReq;
import com.pinai.rcs.entity.req.PointUpdateByCellReq;

import java.awt.*;
import java.util.List;

public interface PointService extends IService<PointDO> {

    /**
     * 根据车辆的实时状态，获取车辆的点信息
     *
     * @param houseX  车辆的真实 x 坐标
     * @param houseY  车辆的真实 y 坐标
     * @param heading 车辆朝向
     * @return 车辆当前点信息
     */
    PointDO getPointByVehicle(Integer houseX, Integer houseY, Integer heading);

    /**
     * 根据地图id获取坐标点信息
     *
     * @param id 坐标点id
     * @return
     */
    List<PointDO> getList(Long id);

    /**
     * 选中单元格修改坐标点
     *
     * @param pubcr
     * @return
     */
    List<PointDO> getPoints(PointUpdateByCellReq pubcr);

    /**
     * 在误差范围内根据真实点坐标获取点信息
     *
     * @param houseX 真实 x 坐标
     * @param houseY 真实 y 坐标
     * @return 点信息
     */
    PointDO getPointWithinUncertainty(Integer houseX, Integer houseY);

    /**
     * 获取休息点
     *
     * @param pointId 起点ID
     * @return 休息点
     */
    PointDO getRestPoint(Long pointId);

    AmrPoint getAmrRestPoint();

    /**
     * 获取货架坐标点数据
     *
     * @param pointId 坐标点id
     * @return
     */
    PointDO getShelfPoint(Long pointId);

    /**
     * 获取坐标点的id
     *
     * @return
     */
    PointDO getPointDO(Long mapId, Double pointX, Double pointY);

    /**
     * 通过二维码获得点
     *
     * @return {@link PointDO}
     */
    PointDO getPointByQrCode(String qrCode);

    /**
     * 得到充电器点列表
     *
     * @return {@link List<PointDO>}
     */
    List<PointDO> getChargerPointList();

    /**
     * 获取选中框
     * @param getCheckCellReq
     * @return
     */
    RestResponse getCheckCell(GetCheckCellReq getCheckCellReq);
}
