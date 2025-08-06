package com.pinai.rcs.annotation;

import com.pinai.rcs.constant.TaskTypeEnum;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface TaskTypeAnnotation {
    TaskTypeEnum value();
}
