package com.pinai.rcs.entity.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class AmrSubTaskReceiveDto {

    /**
     * 目的地点
     */
    private String destinationPointName;

    /**
     * 子订单商品列表
     */
    @NotEmpty
    private List<SubTaskGoodsInfoDto> goodsInfoList;

}
