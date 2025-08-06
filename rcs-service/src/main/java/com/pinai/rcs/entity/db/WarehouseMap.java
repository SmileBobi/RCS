package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * (TWarehouseMap)实体类
 *
 * @author makejava
 * @since 2021-06-10 09:52:21
 */
@Data
@TableName("t_warehouse_map")
@EqualsAndHashCode(callSuper = false)
public class WarehouseMap implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * x(PX)
     */
    private Integer length;

    /**
     * y(PX)
     */
    private Integer width;

    /**
     * 行数
     */
    private Integer lineNumber;

    /**
     * 列数
     */
    private Integer columnNumber;

    /**
     * 地图名称
     */
    private String name;

    /**
     * 地图状态，01：未启用，00：启用
     */
    private String status;

    /**
     * 仓库主键
     */
    private Integer warehouseId;

    /**
     * 当前地图单元格的真实长度
     */
    private Integer houseLength;

    /**
     * 当前地图单元格的真实宽度
     */
    private Integer houseWidth;

    /**
     * 当前地图的真实原地坐标x(mm)
     */
    private Integer houseOriginX;

    /**
     * 当前地图的真实原地坐标y(mm)
     */
    private Integer houseOriginY;

    /**
     * wcs传过来的地图编号
     */
    private String mapCode;

    /**
     * 删除标记【00：已删除；01：未删除】
     */
    private String deleteFlag;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
