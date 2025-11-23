package com.qissa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "child_profiles")
@Data
@NoArgsConstructor
public class ChildProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer age;
    private String avatarUrl;
    private String pin; // 4 цифры для быстрого входа

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private User parent;

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL)
    private List<ReadingProgress> readingProgress = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL)
    private List<Achievement> achievements = new ArrayList<>();

    private Integer totalReadingTime = 0;
    private Integer totalStars = 0;
    private Integer currentLevel = 1;
    private boolean isActive = true;

    public ChildProfile(String name, Integer age, User parent) {
        this.name = name;
        this.age = age;
        this.parent = parent;
        // Генерируем случайный PIN
        this.pin = String.format("%04d", (int)(Math.random() * 10000));
    }
}