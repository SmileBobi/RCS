package com.pinai.rcs.common.constant;

/**
 * 接口返回编码定义接口
 *
 * @author linpl
 */
public interface ResponseCode {

    int codeLength = 4;

    String codeFormat = "%s%0" + codeLength + "d";

    /**
     * 应答编码
     *
     * @return 应答编码
     */
    String getCode();

    /**
     * 应答消息
     *
     * @return 应答消息
     */
    String getMessage();

    /**
     * 应该消息中包含的变量总数
     *
     * @return 应答消息中包含的变量数量
     */
    int getArgs();

    /**
     * 获取指定格式的编码
     *
     * @param prefix    前缀
     * @param code  编码
     * @return  前缀 + 编码（编码长度需要4位，如果不满足，则补领）
     */
    default String formatCode(String prefix, int code) {
        return String.format(codeFormat, prefix, code);
    }
}
