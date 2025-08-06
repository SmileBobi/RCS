package com.pinai.rcs.socket;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.mac.MacEngine;
import com.alibaba.fastjson.JSON;
import com.graphbuilder.math.func.LgFunction;
import com.pinai.rcs.constant.VehicleMessagePath;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 使用套接字
 *
 * @author pinai
 * @date 2021/10/25
 */
@Slf4j
public class useSocket {

    public static byte[] intToByteArray(int i) {
        byte[] result = new byte[4];
        result[0] = (byte) ((i >> 24) & 0xFF);
        result[1] = (byte) ((i >> 16) & 0xFF);
        result[2] = (byte) ((i >> 8) & 0xFF);
        result[3] = (byte) (i & 0xFF);
        return result;
    }

    @Test
    void socketTest() {
        try {
            String msgString = JSON.toJSONString(VehicleMsgBean.builder()
                    .msgType(VehicleOperationEnum.AMR_CHARGE.getCode())
                    .id(IdUtil.simpleUUID())
                    .path(VehicleMessagePath.DRIVEUNIT_COMMAND)
                    .content(null).build());
            Socket socket = new Socket("localhost", 8088);
            OutputStream os = socket.getOutputStream();
            byte[] dataBytes = msgString.getBytes();
            log.error("dataBytesLength:[ {} ]", dataBytes.length);
            byte[] bytes = intToByteArray(dataBytes.length);
            byte[] data = ArrayUtil.addAll(bytes, dataBytes);
            os.write(data);
            os.flush();
            os.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 时间偏移量：无需分
     */
    @Test
    void dateOffset() {
        DateTime offsetHour = DateUtil.offsetHour(DateUtil.date(), -1);
        DateTime parse = DateUtil.parse(offsetHour.toString(), "yyyy-MM-dd HH");
        System.out.println(parse);
        DateUtil.beginOfDay(DateUtil.date());
    }
}
