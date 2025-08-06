package com.pinai.rcs.netty.reply;

import lombok.*;

import java.io.Serializable;

/**
 * AGV 坐标内容
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Coordinate implements Serializable {
    private int x;

    private int y;
}
