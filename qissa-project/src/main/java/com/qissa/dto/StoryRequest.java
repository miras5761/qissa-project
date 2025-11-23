package com.qissa.dto;

import lombok.Data;

import java.util.List;

@Data
public class StoryRequest {
    private String title;
    private String content;
    private String ageGroup;
    private String genre;
    private String language;
    private List<String> tags;
}
