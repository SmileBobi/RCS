package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * AGV 坐标内容
 */
@Data
@AllArgsConstructor
@EqualsAndHashCode
public class AmrContrastPointInfo implements Serializable {
    /**
     * slam地图实际x坐标(mm)
     */
    private int slamX;

    /**
     * slam地图实际y坐标(mm)
     */
    private int slamY;

    /**
     * cad图实际x坐标(mm)
     */
    private int actualX;

    /**
     * cad图实际y坐标(mm)
     */
    private int actualY;
}
