package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import java.util.Map;

// What we send back when a request breaks one or more validation rules
public class ValidationErrorResponseDTO {
    private int status;
    private String message;
    private Map<String, String> fieldErrors; // field name -> what was wrong with it

    public ValidationErrorResponseDTO(int status, String message, Map<String, String> fieldErrors) {
        this.status = status;
        this.message = message;
        this.fieldErrors = fieldErrors;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
