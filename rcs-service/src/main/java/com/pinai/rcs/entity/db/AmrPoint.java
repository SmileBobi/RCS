package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * amr定点
 *
 * @author pinai
 * @date 2021/09/15
 */
@Data
@TableName("t_fixed_point")
@AllArgsConstructor
@NoArgsConstructor
public class AmrPoint {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long mapId;

    private String name;

    private String type;

    private Integer x;

    private Integer y;

    private Double yawAngle;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    @TableLogic
    private String deleteFlag;
}
