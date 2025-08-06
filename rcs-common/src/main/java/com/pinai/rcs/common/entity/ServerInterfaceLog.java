package com.pinai.rcs.common.entity;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.pinai.rcs.common.constant.ResultType;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ServerInterfaceLog implements Serializable {

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.S", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.S", timezone = "GMT+8")
    private Date endTime;

    /**
     * 执行耗时（毫秒）
     */
    private long costMillis;

    /**
     * 客户端IP地址
     */
    private String clientIp;

    /**
     * 服务端IP地址
     */
    private String serverIp;

    /**
     * 结果类型
     */
    private ResultType result;

    /**
     * 请求类名
     */
    private String requestClass;

    /**
     * 请求内容
     */
    private String request;

    /**
     * 应答内容
     */
    private String response;

    /**
     * 异常信息
     */
    private String errorMessage;

    @Override
    public String toString() {
        return JSONUtil.toJsonStr(this);
    }
}
