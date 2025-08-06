package com.pinai.rcs.entity.dto;

import com.pinai.rcs.common.api.resp.PageResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
public class VERPageInitialDto {

    @ApiModelProperty("车辆编号列表")
    private List<String> vehicleIdList;

    @ApiModelProperty("异常类型列表")
    private List<VehicleErrorTypeDto> errorTypeList;

    @ApiModelProperty("异常预警列表")
    private PageResult<VehicleErrorRecordQueryDto> pageResult;
}
