package com.pinai.rcs.common.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.exception.IllegalArgumentException;
import lombok.val;
import org.checkerframework.checker.units.qual.min;

import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ParamUtil {

    private ParamUtil() {
    }

    public static void notNull(Object obj, String errorMessage) {
        if (obj == null) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void notBlank(String str, String errorMessage) {
        if (StrUtil.isEmpty(str)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void notEmpty(Collection<?> collection, String errorMessage) {
        if (CollectionUtil.isEmpty(collection)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void assetTrue(boolean flag, String errorMessage) {
        if (!flag) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void notNullCheckLength(int min, int max, String val, String errorMessage) {
        if (StrUtil.isNotBlank(val)) {
            int length = val.trim().length();
            if (length < min || length > max) {
                throw new IllegalArgumentException(errorMessage);
            }
        }
    }

    public static void notNullCheckRegex(String regexp, String val, String errorMessage) {
        if (StrUtil.isNotBlank(val) && StrUtil.isNotBlank(regexp)) {
            Pattern r = Pattern.compile(regexp);
            Matcher m = r.matcher(val);
            if (!m.matches()) {
                throw new IllegalArgumentException(errorMessage);
            }
        }
    }

}
