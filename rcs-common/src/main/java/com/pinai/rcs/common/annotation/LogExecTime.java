package com.pinai.rcs.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogExecTime {

    /**
     * 执行慢时间，默认1000毫秒
     */
    int slowTime() default 100;

}
