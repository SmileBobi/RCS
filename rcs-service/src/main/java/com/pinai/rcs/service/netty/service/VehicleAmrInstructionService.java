package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.entity.dto.AmrCommodityDto;

import java.util.List;

/**
 * 车辆AMR指令服务
 *
 * @author pinai
 * @date 2021/10/26
 */
public interface VehicleAmrInstructionService {

    /**
     * 移动
     *
     * @param amrId            amr id
     * @param theta            θ
     * @param x                x
     * @param y                y
     * @param pointName        点的名字
     * @param commodityDtoList 商品dto列表
     * @return boolean
     */
    boolean taskMove(String amrId, double theta, int x, int y, String pointName, List<AmrCommodityDto> commodityDtoList);

    /**
     * 暂停
     *
     * @param amrId amr id
     * @return boolean
     */
    boolean pause(String amrId);

    /**
     * 恢复
     *
     * @param amrId amr id
     * @return boolean
     */
    boolean recover(String amrId);

    /**
     * 充电
     *
     * @param amrId amr id
     * @param theta θ
     * @param x     x
     * @param y     y
     * @return boolean
     */
    boolean charge(String amrId, double theta, int x, int y);

    /**
     * 停止充电
     *
     * @param amrId amr id
     * @param theta θ
     * @param x     x
     * @param y     y
     * @return boolean
     */
    boolean stopCharge(String amrId, double theta, int x, int y);

    /**
     * 重定位
     *
     * @param amrId amr id
     * @param theta θ
     * @param x     x
     * @param y     y
     * @return boolean
     */
    boolean relocation(String amrId, double theta, int x, int y);
}
