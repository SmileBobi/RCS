package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务类型缓存枚举
 *
 * @author pinai
 * @date 2021/11/30
 */
@Getter
@AllArgsConstructor
public enum PermissionEnum {
    PARENT_SIGN("#", "顶级目录标志"),
    CATALOGUE("0", "目录"),
    MENU("1", "菜单"),
    BUTTON("2", "按钮"),
    LINK("3", "外链"),
    ;

    private String type;
    private String desc;

    public static PermissionEnum getEnumByType(String type) {
        for (PermissionEnum cellSetEnum : PermissionEnum.values()) {
            if (cellSetEnum.getType().equals(type)) {
                return cellSetEnum;
            }
        }
        return null;
    }

}
