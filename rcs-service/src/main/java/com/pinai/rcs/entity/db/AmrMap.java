package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;
import java.io.Serializable;

@Data
@TableName("t_amr_map")
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class AmrMap implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 地图名
     */
    private String name;
    /**
     * 显示高度（px）
     */
    private Integer length;
    /**
     * 显示宽度(PX)
     */
    private Integer width;
    /**
     * 实际高度
     */
    private Integer houseLength;
    /**
     * 实际宽度
     */
    private Integer houseWidth;
    /**
     * slam地图实际x坐标(mm)
     */
    private Integer slamX;
    /**
     * slam地图实际y坐标(mm)
     */
    private Integer slamY;
    /**
     * cad图实际x坐标(mm)
     */
    private Integer actualX;
    /**
     * cad图实际y坐标(mm)
     */
    private Integer actualY;
    /**
     * amr地图背景图
     */
    private byte[] image;
    /**
     * 地图状态，01：未启用，00：启用
     */
    private String status;
    /**
     * 删除标记【0：未删除；1：已删除】
     */
    @TableLogic
    private String deleteFlag;
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
