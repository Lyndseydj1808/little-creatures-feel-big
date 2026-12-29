package com.lyndsey.littlecreatures.little_creatures_backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// 404: there is no parent with that id
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ParentNotFoundException extends RuntimeException {
    public ParentNotFoundException(String message) {
        super(message);
    }
}
