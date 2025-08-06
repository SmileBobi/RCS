package com.pinai.rcs.annotation;

import com.pinai.rcs.constant.DeviceTypeEnum;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface DeviceTypeAnnotation {

    DeviceTypeEnum value();

}
