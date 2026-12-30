package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import com.lyndsey.littlecreatures.little_creatures_backend.model.Parent;

public class ParentResponseDTO {
    private int parentId;
    private String email;
    private String firstName;
    private String lastName;

    // Copies only what is safe to send to the browser
    public ParentResponseDTO(Parent parent) {
        this.parentId = parent.getParentId();
        this.email = parent.getEmail();
        this.firstName = parent.getFirstName();
        this.lastName = parent.getLastName();
    }

    public int getParentId() {
        return parentId;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

}
