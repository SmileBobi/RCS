package com.pinai.rcs.entity.dto;

import lombok.Data;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
public class StopChargeTaskReceiveDto extends BaseTaskReceiveDto {

    private String vehicleId;

}
