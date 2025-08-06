package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 路径是否显示
 */
@Getter
@AllArgsConstructor
public enum ShowEnum {
    DISPLAY("00", "显示路径预览"),
    CLOSE("01", "关闭路径预览")
    ;

    private String type;
    private String desc;

    public static ShowEnum getEnumByType(String type) {
        for (ShowEnum showEnum : ShowEnum.values()) {
            return showEnum;
        }
        return null;
    }
}
