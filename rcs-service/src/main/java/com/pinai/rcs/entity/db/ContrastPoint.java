package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.io.Serializable;

@Data
@TableName("t_contrast_point")
@AllArgsConstructor
@NoArgsConstructor
public class ContrastPoint implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * amr地图id
     */
    private Long amrMapId;
    /**
     * cad图实际x坐标(m)
     */
    private Double actualX;
    /**
     * cad图实际y坐标(m)
     */
    private Double actualY;
    /**
     * slam地图实际x坐标(m)
     */
    private Double slamX;
    /**
     * slam地图实际y坐标(m)
     */
    private Double slamY;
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
