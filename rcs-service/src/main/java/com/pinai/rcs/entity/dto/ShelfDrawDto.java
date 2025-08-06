package com.pinai.rcs.entity.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShelfDrawDto {
    /**
     *货架ID
     */
    private Integer id;

    /**
     *坐标ID
     */
    private Long pointId;

    /**
     * 单元格X坐标
     */
    private Integer x;

    /**
     * 单元格Y坐标
     */
    private Integer y;

    /**
     * 矩形的长度（X轴）
     */
    private Integer length;

    /**
     * 矩形的宽度（y轴）
     */
    private Integer width;

    /**
     *货架类型
     */
    private String type;

    /**
     *货架方向
     */
    private Double direction;

    /**
     * 二维码序列
     */
    private String qrCode;

    /**
     * 货架编码
     */
    private String shelfCode;

    /**
     * 货架状态【00：执行任务中；01：空闲】
     */
    private String state;

    /**
     * 主任务ID
     */
    private String taskId;
}
