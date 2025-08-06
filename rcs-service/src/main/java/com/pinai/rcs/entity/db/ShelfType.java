package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * (TShelfType)实体类
 *
 * @author makejava
 * @since 2021-06-04 17:04:20
 */
@Data
@TableName("t_shelf_type")
@EqualsAndHashCode(callSuper = false)
public class ShelfType implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 货架类型
     */
    private String goodsShelfType;
    /**
     * 货架名字
     */
    private String ShelfName;
    /**
     * 层数
     */
    private Integer layerNumber;
    /**
     * 长cm
     */
    private Double length;
    /**
     * 宽cm
     */
    private Double width;
    /**
     * 高cm
     */
    private Object height;
    /**
     * 标准货架描述
     */
    private String remark;
}
