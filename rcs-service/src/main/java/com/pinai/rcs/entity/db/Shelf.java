package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.io.Serializable;

/**
 * (TShelf)实体类
 *
 * @author makejava
 * @since 2021-06-04 17:20:02
 */
@Data
@TableName("t_shelf")
@EqualsAndHashCode(callSuper = false)
public class Shelf implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 货架编码
     */
    private String shelfCode;
    /**
     * 仓库ID
     */
    private Integer warehouseId;
    /**
     * 地图ID
     */
    private Long mapId;
    /**
     * 坐标ID
     */
    private Long pointId;
    /**
     * 真实坐标x
     */
    private Integer x;
    /**
     * 真实坐标y
     */
    private Integer y;
    /**
     * 货架状态【00：执行任务中；01：空闲】
     */
    private String state;
    /**
     * 类型【00：单层货架；01：多层货架】
     */
    private String type;
    /**
     * 货架方向，以A面背对工作站为0度，A面对着工作站为180度，初始A面背对工作站及0度
     */
    private Double direction;
    /**
     * 二维码序列
     */
    private String qrCode;
    /**
     * 创建人
     */
    private String creater;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 删除标记【00：已删除；01：未删除】
     */
    private String deleteFlag;
    /**
     * 启用状态 01-未启用；00-启用
     */
    private String enabled;
    /**
     * 是真实货架还是模拟货架 1：真实，0：模拟
     */
    private Integer realShelf;

    /**
     * 主任务ID
     */
    @TableField("taskId")
    private String taskId;

    /**
     * 初始坐标ID
     */
    private Long initPointId;
}
