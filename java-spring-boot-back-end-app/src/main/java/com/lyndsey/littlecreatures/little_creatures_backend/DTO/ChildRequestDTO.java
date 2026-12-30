package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChildRequestDTO {
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be at most 255 characters long")
    private String name;
    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 17, message = "Age must be at most 17")
    private int age;
    @Min(value = 0, message = "Star count cannot be negative")
    private Integer starCount; // optional: null means "not sent"
    @NotBlank(message = "Creature choice is required")
    @Size(max = 255, message = "Creature choice must be at most 255 characters long")
    private String creatureChoice;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Integer getStarCount() {
        return starCount;
    }

    public void setStarCount(Integer starCount) {
        this.starCount = starCount;
    }

    public String getCreatureChoice() {
        return creatureChoice;
    }

    public void setCreatureChoice(String creatureChoice) {
        this.creatureChoice = creatureChoice;
    }
}
