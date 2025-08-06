package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@EqualsAndHashCode
@NoArgsConstructor
public class CanvasToSlamPointInfo {

    /**
     * 缩放比例(实际高度/显示高度)
     */
    private Double proportion;

    /**
     * slam地图参照点x坐标
     */
    private Integer originSlamX;

    /**
     * slam地图参照点y坐标
     */
    private Integer originSlamY;

    /**
     * cad图参照点x坐标
     */
    private Integer originActualX;

    /**
     * cad图参照点y坐标
     */
    private Integer originActualY;

    /**
     * slam地图当前x坐标
     */
    private Integer canvasX;

    /**
     * slam地图当前y坐标
     */
    private Integer canvasY;

}
