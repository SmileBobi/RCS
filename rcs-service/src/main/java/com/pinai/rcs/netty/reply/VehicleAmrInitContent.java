package com.pinai.rcs.netty.reply;

import lombok.Data;

@Data
public class VehicleAmrInitContent {
    /**
     * amrId
     */
    private String amrId;
    /**
     * AMR IP地址
     */
    private String host;
}
