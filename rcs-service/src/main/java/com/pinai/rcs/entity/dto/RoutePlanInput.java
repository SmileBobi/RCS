package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RoutePlanInput {

    /**
     * 地图ID
     */
    private Long mapId;

    /**
     * 起点坐标ID
     */
    private Long srcPointId;

    /**
     * 终点坐标ID
     */
    private Long desPointId;

    /**
     * 是否托着货架
     */
    private boolean underShelf;

    /**
     * 车辆ID
     */
    private String vehicleId;

}
