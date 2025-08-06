package com.pinai.rcs.service;

import com.pinai.rcs.entity.dto.RoutePlanInput;
import com.pinai.rcs.netty.reply.Coordinate;

import java.util.List;

public interface RoutePlanService {

    /**
     * 路径规划
     *
     * @param routePlanInput 路径规划入参
     * @return 路径列表
     */
    List<Coordinate> routePlan(RoutePlanInput routePlanInput);

    /**
     * 重新路径规划
     *
     * @param routePlanInput 重新路径规划入参
     * @return 路径点列表
     */
    List<Coordinate> reRoutePlan(RoutePlanInput routePlanInput);

}
