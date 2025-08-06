package com.pinai.rcs.entity.dto;

import com.pinai.rcs.constant.TaskTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AloneMoveTaskReceiveDto extends BaseTaskReceiveDto {

    /**
     * 车辆ID
     */
    private String vehicleId;

}
