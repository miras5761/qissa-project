package com.qissa.service;

import com.qissa.dto.AIStoryRequest;
import com.qissa.model.Story;
import com.qissa.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIStoryService {

    @Value("${openai.api.key:demo-key}")
    private String openAiApiKey;

    private final UserService userService;
    private final StoryService storyService;

    public Story generateStory(AIStoryRequest request) {
        // В демо-режиме используем заглушку
        if ("demo-key".equals(openAiApiKey)) {
            return generateDemoStory(request);
        }

        try {
            // В реальной реализации здесь будет вызов OpenAI API
            // Пока используем демо-версию
            String generatedText = generateWithOpenAI(request);
            return createStoryFromAIText(generatedText, request);

        } catch (Exception e) {
            // Если API не доступно, возвращаем демо-сказку
            return generateDemoStory(request);
        }
    }

    private String generateWithOpenAI(AIStoryRequest request) {
        // Заглушка для реальной реализации OpenAI API
        // В реальном проекте здесь будет HTTP запрос к OpenAI
        return buildPrompt(request) + "\n\n[Здесь будет сгенерированная сказка от OpenAI]";
    }

    private Story generateDemoStory(AIStoryRequest request) {
        String demoContent = String.format(
                "# Сказка про %s\n\n" +
                        "В далекой-далекой %s жил-был %s. %s всегда было %s, и все вокруг его любили.\n\n" +
                        "Однажды %s решил отправиться в удивительное приключение, чтобы %s. " +
                        "По пути он встретил много интересных персонажей:\n\n" +
                        "- Мудрую сову, которая дала ему ценный совет\n" +
                        "- Веселого зайчика, который стал его другом\n" +
                        "- Доброго медведя, который помог преодолеть препятствия\n\n" +
                        "В конце своего путешествия %s понял важную истину: %s - это самое ценное, что есть в жизни. " +
                        "Вернувшись домой, %s поделился своим открытием со всеми жителями %s, " +
                        "и с тех пор все стали жить в мире и гармонии.\n\n" +
                        "**Мораль сказки**: Дружба и взаимопомощь помогают преодолеть любые трудности!",
                request.getHero(), request.getSetting(), request.getHero(), request.getHero(),
                request.getMood(), request.getHero(), request.getEducationalGoal(),
                request.getHero(), request.getEducationalGoal(), request.getHero(),
                request.getSetting()
        );

        return createStoryFromAIText(demoContent, request);
    }

    private Story createStoryFromAIText(String content, AIStoryRequest request) {
        User parent = userService.getParentByChildId(request.getChildId());

        Story story = new Story();
        story.setTitle("Сказка про " + request.getHero());
        story.setContent(content);
        story.setAIGenerated(true);
        story.setAiPrompt(buildPrompt(request));
        story.setAgeGroup(determineAgeGroup(request.getTargetAge()));
        story.setLanguage(request.getLanguage());
        story.setGenre("ai-generated");
        story.setAuthor(parent);
        story.setEstimatedReadingTime(calculateReadingTime(content));

        return storyService.saveStory(story);
    }

    private String buildPrompt(AIStoryRequest request) {
        return String.format(
                "Напиши детскую сказку для ребенка %d лет со следующими параметрами:\n" +
                        "Главный герой: %s\n" +
                        "Место действия: %s\n" +
                        "Настроение: %s\n" +
                        "Цель: %s\n" +
                        "Язык: %s\n" +
                        "Сказка должна быть поучительной, доброй и содержать интерактивные элементы. " +
                        "Длина: примерно 500-700 слов.",
                request.getTargetAge(), request.getHero(), request.getSetting(),
                request.getMood(), request.getEducationalGoal(), request.getLanguage()
        );
    }

    private String determineAgeGroup(Integer age) {
        if (age == null) return "3-5";
        if (age <= 5) return "3-5";
        if (age <= 8) return "6-8";
        return "9-12";
    }

    private Integer calculateReadingTime(String content) {
        if (content == null || content.trim().isEmpty()) {
            return 5;
        }
        int wordCount = content.split("\\s+").length;
        return Math.max(1, wordCount / 200);
    }

    // Метод для экранирования JSON (если понадобится для реального API)
    private String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}