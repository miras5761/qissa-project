package com.qissa.dto;

import lombok.Data;

@Data
public class StoryResponse {
    private Long id;
    private String title;
    private String content;
    private String ageGroup;
    private String genre;
    private Integer estimatedReadingTime;
    private String coverImageUrl;
    private String authorName;
    private Double rating;
    private boolean completed;
    private Integer progress;

    public StoryResponse(com.qissa.model.Story story, boolean completed, Integer progress) {
        this.id = story.getId();
        this.title = story.getTitle();
        this.content = story.getContent();
        this.ageGroup = story.getAgeGroup();
        this.genre = story.getGenre();
        this.estimatedReadingTime = story.getEstimatedReadingTime();
        this.coverImageUrl = story.getCoverImageUrl();
        this.authorName = story.getAuthor().getFirstName() + " " + story.getAuthor().getLastName();
        this.rating = story.getRating();
        this.completed = completed;
        this.progress = progress;
    }
}