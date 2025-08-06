package com.pinai.rcs.entity.req;

import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 车辆任务要求
 *
 * @author pinai
 * @date 2021/11/18
 */
@Data
@ApiModel(value = "AMR调度任务请求参数")
public class AmrVehicleTaskReq extends BaseVehicleTaskReq {
    @ApiModelProperty(value = "AMR方向")
    private double theta;

    @ApiModelProperty(value = "AMR点名称")
    private String amrPointName;

    @ApiModelProperty(value = "商品信息列表")
    private List<SubTaskGoodsInfoReq> goodsInfoList;
}
