package com.pinai.rcs.entity.dto;

import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.AmrPoint;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
public class AmrMapChargingPointDto extends AmrMap {

    private List<AmrPoint> children;

}
