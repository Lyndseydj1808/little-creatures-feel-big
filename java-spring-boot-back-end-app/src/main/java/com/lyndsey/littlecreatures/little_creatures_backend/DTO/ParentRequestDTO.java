package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import com.lyndsey.littlecreatures.little_creatures_backend.validation.MaxBytes;
import jakarta.validation.constraints.*;

public class ParentRequestDTO {
    @Email(message = "Please enter a valid email address")
    @NotBlank(message = "Email is required")
    @Size(max = 255, message = "Email must be at most 255 characters long")
    private String email;
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    // BCrypt, which hashes the password, can only handle 72 bytes. Accented letters and emoji use more than one.
    @MaxBytes(value = 72, message = "Password is too long. Please use 72 characters or fewer (accents and emoji count as more than one)")
    private String password;
    @NotBlank(message = "First name is required")
    @Size(max = 255, message = "First name must be at most 255 characters long")
    private String firstName;
    @NotBlank(message = "Last name is required")
    @Size(max = 255, message = "Last name must be at most 255 characters long")
    private String lastName;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}


