package com.qissa.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "interactive_elements")
@Data
@NoArgsConstructor
public class InteractiveElement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id")
    private Story story;

    private Integer position; // позиция в тексте
    private String elementType; // "animation", "sound", "choice", "quiz"
    private String triggerWord; // слово, при нажатии на которое активируется
    private String animationUrl;
    private String soundUrl;
    private String choiceText;
    private String correctAnswer; // для квизов
    private String explanation; // объяснение для квизов

    public InteractiveElement(Story story, String elementType, String triggerWord, Integer position) {
        this.story = story;
        this.elementType = elementType;
        this.triggerWord = triggerWord;
        this.position = position;
    }
}