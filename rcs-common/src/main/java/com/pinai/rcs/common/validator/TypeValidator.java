package com.pinai.rcs.common.validator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 用户验证状态是否在指定范围内的注解
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Constraint(validatedBy = TypeValidatorClass.class)
public @interface TypeValidator {
    String[] value() default {};

    String message() default "type is not found";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
