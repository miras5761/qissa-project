package com.qissa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parent_settings")
@Data
@NoArgsConstructor
public class ParentSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Integer dailyReadingTimeLimit = 60; // лимит чтения в минутах в день
    private Boolean allowAIStoryGeneration = true;
    private Boolean requireApprovalForAIStories = false;
    private String allowedAgeGroups = "3-5,6-8,9-12"; // разрешенные возрастные группы
    private Boolean enableProgressTracking = true;
    private Boolean enableSound = true;
    private String preferredLanguage = "ru";
    private Boolean bedtimeMode = true;
    private Integer bedtimeHour = 21; // время отключения приложения

    public ParentSettings(User user) {
        this.user = user;
    }
}