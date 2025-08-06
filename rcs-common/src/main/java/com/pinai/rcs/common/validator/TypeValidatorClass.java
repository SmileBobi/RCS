package com.pinai.rcs.common.validator;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class TypeValidatorClass implements ConstraintValidator<TypeValidator, String> {
    private String[] values;

    public void initialize(TypeValidator typeValidator) {
        this.values = typeValidator.value();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
        boolean isValid = false;
        if (value == null) {
            //当状态为空时使用默认值
            return true;
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                isValid = true;
                break;
            }
        }
        return isValid;
    }
}
