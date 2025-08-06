package com.pinai.rcs.common.api.resp;

import com.pinai.rcs.common.constant.CommonResponseCode;
import com.pinai.rcs.common.constant.ResponseCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * Rest 接口返回类型
 *
 * @param <T> 返回类型泛型
 * @author linpl
 */
@Data
@ApiModel(description = "REST接口应答")
public class RestResponse<T> implements Serializable {

    public static final RestResponse OK_VOID = RestResponse.ok(null);

    public static final RestResponse FAIL_SERVER_ERROR = RestResponse.fail(CommonResponseCode.SERVER_ERROR);

    @ApiModelProperty(value = "业务是否成功", required = true)
    private boolean success;

    @ApiModelProperty(value = "应答数据，若业务失败则为null")
    private T data;

    @ApiModelProperty(value = "应答编码，若业务成功则返回99990000", required = true)
    private String code;

    @ApiModelProperty(value = "应答消息，根据应答编码设置", required = true)
    private String message;

    /**
     * 业务操作成功，并且返回数据和通用message
     */
    public static <T> RestResponse<T> ok(T data) {
        RestResponse<T> resp = new RestResponse<>();
        resp.success = true;
        resp.data = data;
        resp.code = CommonResponseCode.SUCCESS.getCode();
        resp.message = CommonResponseCode.SUCCESS.getMessage();
        return resp;
    }

    /**
     * 业务操作成功，返回数据和自定义message
     * 使用场景：业务有自定义成功消息的场景
     */
    public static <T> RestResponse<T> ok(T data, ResponseCode responseCode) {
        RestResponse<T> resp = ok(data);
        if (responseCode != null) {
            resp.setMessage(responseCode.getMessage());
        }
        return resp;
    }

    /**
     * 业务操作成功，只返回成功描述，不返回数据
     */
    public static <T> RestResponse<T> ok(ResponseCode responseCode) {
        return ok(null, responseCode);
    }

    /**
     * 业务操作失败，返回自定义信息
     */
    public static <T> RestResponse<T> fail(ResponseCode responseCode, Object... args) {
        return fail(responseCode.getCode(), String.format(responseCode.getMessage(), args));
    }

    public static <T> RestResponse<T> fail(String code, String message) {
        RestResponse<T> resp = new RestResponse<>();
        resp.success = false;
        resp.data = null;
        resp.code = code;
        resp.message = message;
        return resp;
    }

    /**
     * 失败:系统错误code、自定义错误信息
     *
     * @param message 消息
     * @return {@link RestResponse<T>}
     */
    public static <T> RestResponse<T> fail(String message) {
        return RestResponse.fail(CommonResponseCode.SERVER_ERROR.getCode(), message);
    }
}
