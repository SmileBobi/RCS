package com.pinai.rcs.entity.dto;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.PageRequest;

/**
 * 车辆移除通知
 *
 * @author pinai
 * @date 2021/10/14
 */
@Data
@Builder
public class VehicleRemovedDto {

    private String vehicleId;

    private String deviceType;

}
