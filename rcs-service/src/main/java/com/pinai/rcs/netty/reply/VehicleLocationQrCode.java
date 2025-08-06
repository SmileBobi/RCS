package com.pinai.rcs.netty.reply;

import lombok.Data;

import java.io.Serializable;

/**
 * 车辆位置的二维码
 *
 * @author pinai
 * @date 2021/07/07
 */
@Data
public class VehicleLocationQrCode implements Serializable {
    private String qrCode;
    private int x;
    private int y;
    private String allPoint;
}
