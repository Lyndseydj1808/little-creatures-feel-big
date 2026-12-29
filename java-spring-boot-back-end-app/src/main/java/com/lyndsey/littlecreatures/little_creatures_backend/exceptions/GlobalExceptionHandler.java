package com.lyndsey.littlecreatures.little_creatures_backend.exceptions;

import com.lyndsey.littlecreatures.little_creatures_backend.DTO.ValidationErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// The "front desk" for every controller: errors come here so the reply is written in one place
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Spring throws MethodArgumentNotValidException when a @Valid request breaks a DTO rule
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponseDTO handleValidationErrors(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            // if one field broke two rules, keep the first message
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        return new ValidationErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Validation failed", fieldErrors);
    }
}
