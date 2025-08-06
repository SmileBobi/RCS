package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public abstract class BaseTaskReceiveDto {

    /**
     * 地图 ID
     */
    private Long mapId;

    /**
     * 目的地
     */
    private Long destination;

    /**
     * 设备类型，01-AGV，02-AMR
     */
    private String deviceType;

    /**
     * 优先级
     */
    private int priority;

}
