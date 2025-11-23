package com.qissa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stories")
@Data
@NoArgsConstructor
public class Story {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String language = "ru";
    private String ageGroup;
    private String genre;
    private Integer estimatedReadingTime;
    private String coverImageUrl;
    private String audioFileUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    private boolean isAIGenerated = false;
    private String aiPrompt;

    @ElementCollection
    private List<String> tags = new ArrayList<>();

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL)
    private List<InteractiveElement> interactiveElements = new ArrayList<>();

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL)
    private List<ReadingProgress> readingProgress = new ArrayList<>();

    private Double rating = 0.0;
    private Integer readCount = 0;
    private boolean isPublished = true;

    public Story(String title, String content, String ageGroup, String genre, com.qissa.model.User author) {
        this.title = title;
        this.content = content;
        this.ageGroup = ageGroup;
        this.genre = genre;
        this.author = author;
        this.estimatedReadingTime = calculateReadingTime(content);
    }

    private Integer calculateReadingTime(String content) {
        int wordCount = content.split("\\s+").length;
        return Math.max(1, wordCount / 200); // 200 слов в минуту
    }
}