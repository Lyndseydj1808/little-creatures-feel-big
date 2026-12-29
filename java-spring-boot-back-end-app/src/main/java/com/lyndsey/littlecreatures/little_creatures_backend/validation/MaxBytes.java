package com.lyndsey.littlecreatures.little_creatures_backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Our own validation rule, used like @Size, but it counts bytes instead of characters.
// This file is only the label. MaxBytesValidator does the actual checking.
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MaxBytesValidator.class)
public @interface MaxBytes {
    int value(); // the most bytes allowed, for example @MaxBytes(72)

    String message() default "Value is too long";

    // Every validation annotation must have these two, even when they are not used
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
