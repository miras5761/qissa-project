package com.qissa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reading_progress")
@Data
@NoArgsConstructor
public class ReadingProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private com.qissa.model.ChildProfile child;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id")
    private com.qissa.model.Story story;

    private Integer currentPosition = 0; // текущая позиция в тексте
    private boolean completed = false;
    private Integer readingTime = 0; // в минутах
    private Integer starsEarned = 0;

    private LocalDateTime startedAt;
    private LocalDateTime lastReadAt;
    private LocalDateTime completedAt;

    public ReadingProgress(com.qissa.model.ChildProfile child, com.qissa.model.Story story) {
        this.child = child;
        this.story = story;
        this.startedAt = LocalDateTime.now();
        this.lastReadAt = LocalDateTime.now();
    }
}