package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@TableName("t_enclosure")
@Data
public class AmrEnclosure {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 地图上标识
     */
    private Long mapId;

    /**
     * 地图名
     */
    private String name;

    /**
     * 点
     */
    private String points;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 删除标记
     */
    @TableLogic
    private String deleteFlag;

}
