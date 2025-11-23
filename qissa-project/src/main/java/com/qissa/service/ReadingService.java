package com.qissa.service;

import com.qissa.model.ChildProfile;
import com.qissa.model.ReadingProgress;
import com.qissa.model.Story;
import com.qissa.repository.ChildProfileRepository;
import com.qissa.repository.ReadingProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReadingService {

    private final ReadingProgressRepository readingProgressRepository;
    private final ChildProfileRepository childProfileRepository; // Добавлен репозиторий для ChildProfile
    private final StoryService storyService;

    public ReadingProgress startReading(Long childId, Long storyId) {
        // Используем ChildProfileRepository вместо приведения типа
        ChildProfile child = childProfileRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Child profile not found"));

        Story story = storyService.getStoryById(storyId);

        Optional<ReadingProgress> existingProgress =
                readingProgressRepository.findByChildIdAndStoryId(childId, storyId);

        if (existingProgress.isPresent()) {
            return existingProgress.get();
        }

        ReadingProgress progress = new ReadingProgress(child, story);
        return readingProgressRepository.save(progress);
    }

    public ReadingProgress updateProgress(Long childId, Long storyId, Integer position, Integer readingTime) {
        ReadingProgress progress = readingProgressRepository
                .findByChildIdAndStoryId(childId, storyId)
                .orElseThrow(() -> new RuntimeException("Reading progress not found"));

        progress.setCurrentPosition(position);
        progress.setReadingTime(readingTime);
        progress.setLastReadAt(LocalDateTime.now());

        // Если достигнут конец истории, отмечаем как завершенную
        Story story = progress.getStory();
        if (position >= story.getContent().length() * 0.9) { // 90% текста прочитано
            progress.setCompleted(true);
            progress.setCompletedAt(LocalDateTime.now());
            progress.setStarsEarned(calculateStars(readingTime, story.getEstimatedReadingTime()));

            // Обновляем статистику ребенка
            updateChildStatistics(childId, readingTime, progress.getStarsEarned());
        }

        return readingProgressRepository.save(progress);
    }

    public ReadingProgress completeStory(Long childId, Long storyId) {
        ReadingProgress progress = readingProgressRepository
                .findByChildIdAndStoryId(childId, storyId)
                .orElseThrow(() -> new RuntimeException("Reading progress not found"));

        Story story = progress.getStory();
        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        progress.setCurrentPosition(story.getContent().length());
        progress.setStarsEarned(3); // Максимальное количество звезд за завершение

        updateChildStatistics(childId, progress.getReadingTime(), 3);

        return readingProgressRepository.save(progress);
    }

    private void updateChildStatistics(Long childId, Integer readingTime, Integer stars) {
        // Используем ChildProfileRepository вместо приведения типа
        ChildProfile child = childProfileRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Child profile not found"));

        child.setTotalReadingTime(child.getTotalReadingTime() + readingTime);
        child.setTotalStars(child.getTotalStars() + stars);

        // Обновляем уровень на основе набранных звезд
        child.setCurrentLevel(child.getTotalStars() / 10 + 1);

        // Сохраняем обновленного ребенка
        childProfileRepository.save(child);
    }

    private Integer calculateStars(Integer actualTime, Integer estimatedTime) {
        if (estimatedTime == null || estimatedTime == 0) {
            return 3; // Если время не указано, даем максимальное количество звезд
        }
        if (actualTime <= estimatedTime) return 3;
        if (actualTime <= estimatedTime * 1.5) return 2;
        return 1;
    }
}