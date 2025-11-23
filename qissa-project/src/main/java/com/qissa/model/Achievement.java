package com.qissa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "achievements")
@Data
@NoArgsConstructor
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String iconUrl;
    private AchievementType type;
    private Integer points;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private ChildProfile child;

    private LocalDateTime achievedAt;

    public Achievement(String name, String description, AchievementType type, Integer points, ChildProfile child) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.points = points;
        this.child = child;
        this.achievedAt = LocalDateTime.now();
    }

    public enum AchievementType {
        READING_STREAK, STORY_COMPLETION, TIME_MILESTONE, CREATOR
    }
}