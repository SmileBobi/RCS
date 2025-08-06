package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * amr指令发布dto
 *
 * @author pinai
 * @date 2021/11/17
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AmrInstructionIssuedDto {
    /**
     * AMR ID
     */
    private String amrId;

    /**
     * 动作指令
     */
    private String operationCode;

    /**
     * 动作指令 ID
     */
    private String operationId;

    /**
     * 目标位置方向Theta（安全移动的角度）
     */
    private double theta;

    /**
     * 目标位置坐标 X（安全移动的 x 坐标）
     */
    private int x;
    /**
     * 目标位置坐标 Y（安全移动的 y 坐标）
     */
    private int y;

    /**
     * 点的名字
     */
    private String pointName;

    /**
     * Amr商品信息列表
     */
    private List<AmrCommodityDto> amrCommodityDtoList;

    /**
     * 开始时间
     */
    private String beginTime;
}
