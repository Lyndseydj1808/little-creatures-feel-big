package com.lyndsey.littlecreatures.little_creatures_backend.DTO;

import com.lyndsey.littlecreatures.little_creatures_backend.model.Child;

public class ChildResponseDTO {
    private int childId;
    private String name;
    private int age;
    private int starCount;
    private String creatureChoice;
    private int parentId;

    // Copies only what is safe to send to the browser
    public ChildResponseDTO(Child child) {
        this.childId = child.getChildId();
        this.name = child.getName();
        this.age = child.getAge();
        this.starCount = child.getStarCount();
        this.creatureChoice = child.getCreatureChoice();
        this.parentId = child.getParent().getParentId();
    }

    public int getChildId() {
        return childId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getStarCount() {
        return starCount;
    }

    public String getCreatureChoice() {
        return creatureChoice;
    }

    public int getParentId() {
        return parentId;
    }

}
