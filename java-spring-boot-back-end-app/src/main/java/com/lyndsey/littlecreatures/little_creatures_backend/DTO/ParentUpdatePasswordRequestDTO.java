package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import com.lyndsey.littlecreatures.little_creatures_backend.validation.MaxBytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ParentUpdatePasswordRequestDTO {
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    // BCrypt, which hashes the password, can only handle 72 bytes. Accented letters and emoji use more than one.
    @MaxBytes(value = 72, message = "Password is too long. Please use 72 characters or fewer (accents and emoji count as more than one)")
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
