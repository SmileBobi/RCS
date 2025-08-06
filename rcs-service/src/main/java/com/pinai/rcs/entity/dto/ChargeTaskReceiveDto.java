package com.pinai.rcs.entity.dto;

import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
public class ChargeTaskReceiveDto extends BaseTaskReceiveDto {

    private String vehicleId;

}
