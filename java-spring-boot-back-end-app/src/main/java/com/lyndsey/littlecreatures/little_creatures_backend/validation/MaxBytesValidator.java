package com.lyndsey.littlecreatures.little_creatures_backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.charset.StandardCharsets;

// The checker behind @MaxBytes. "MaxBytes, String" means: handles the @MaxBytes label on String fields.
public class MaxBytesValidator implements ConstraintValidator<MaxBytes, String> {
    private int maxBytes;

    // Runs first: reads the number written in the annotation
    @Override
    public void initialize(MaxBytes annotation) {
        this.maxBytes = annotation.value();
    }

    // Returns true if the value is allowed
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // a missing value is @NotBlank's job
        }
        return value.getBytes(StandardCharsets.UTF_8).length <= maxBytes;
    }
}
