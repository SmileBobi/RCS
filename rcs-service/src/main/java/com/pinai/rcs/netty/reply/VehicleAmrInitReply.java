package com.pinai.rcs.netty.reply;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehicleAmrInitReply {
    /**
     * 地图名
     */
    private String mapName;
    /**
     * 电子围栏
     */
    private String forbiddenArea;
}
