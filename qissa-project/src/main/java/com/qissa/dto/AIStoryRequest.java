package com.qissa.dto;

import lombok.Data;

@Data
public class AIStoryRequest {
    private String hero;
    private String setting;
    private String mood;
    private String educationalGoal;
    private String language = "ru";
    private Integer targetAge;
    private Long childId;
}
