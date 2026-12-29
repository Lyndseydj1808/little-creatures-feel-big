package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ParentUpdateAccountRequestDTO {
    @Email(message = "Please enter a valid email address")
    @NotBlank(message = "Email is required")
    @Size(max = 255, message = "Email must be at most 255 characters long")
    private String email;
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
