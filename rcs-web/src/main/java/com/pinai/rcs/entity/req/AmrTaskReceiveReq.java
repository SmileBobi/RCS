package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@ApiModel(value = "AMR任务接口请求参数")
public class AmrTaskReceiveReq extends BaseTaskReceiveReq {

    @ApiModelProperty(value = "终点名称", required = true)
    @NotBlank(message = "终点不能为空")
    private String destinationPointName;

    @ApiModelProperty(value = "AMR子任务列表", required = true)
    List<AmrSubTaskReceiveReq> amrSubTaskReceiveReqs;

}
