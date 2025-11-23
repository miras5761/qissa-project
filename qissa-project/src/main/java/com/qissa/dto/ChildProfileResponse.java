package com.qissa.dto;

import lombok.Data;

@Data
public class ChildProfileResponse {
    private Long id;
    private String name;
    private Integer age;
    private String avatarUrl;
    private Integer totalReadingTime;
    private Integer totalStars;
    private Integer currentLevel;

    public ChildProfileResponse(com.qissa.model.ChildProfile child) {
        this.id = child.getId();
        this.name = child.getName();
        this.age = child.getAge();
        this.avatarUrl = child.getAvatarUrl();
        this.totalReadingTime = child.getTotalReadingTime();
        this.totalStars = child.getTotalStars();
        this.currentLevel = child.getCurrentLevel();
    }
}