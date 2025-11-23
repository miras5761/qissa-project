package com.qissa.service;

import com.qissa.dto.StoryRequest;
import com.qissa.dto.StoryResponse;
import com.qissa.model.ChildProfile;
import com.qissa.model.Story;
import com.qissa.model.User;
import com.qissa.repository.ChildProfileRepository;
import com.qissa.repository.ReadingProgressRepository;
import com.qissa.repository.StoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StoryService {

    private final StoryRepository storyRepository;
    private final ReadingProgressRepository readingProgressRepository;
    private final UserService userService;
    private final ChildProfileRepository childProfileRepository; // Добавлен репозиторий для ChildProfile

    public List<StoryResponse> getFilteredStories(String ageGroup, String genre, String language, Integer maxDuration, Long childId) {
        List<Story> stories = storyRepository.findByFilters(ageGroup, genre, language, maxDuration);

        return stories.stream().map(story -> {
            boolean completed = false;
            Integer progress = 0;

            if (childId != null) {
                Optional<com.qissa.model.ReadingProgress> progressOpt = readingProgressRepository.findByChildIdAndStoryId(childId, story.getId());
                if (progressOpt.isPresent()) {
                    com.qissa.model.ReadingProgress readingProgress = progressOpt.get();
                    completed = readingProgress.isCompleted();
                    progress = readingProgress.getCurrentPosition();
                }
            }

            return new StoryResponse(story, completed, progress);
        }).collect(Collectors.toList());
    }

    public List<StoryResponse> getRecommendedStories(Long childId) {
        // Используем ChildProfileRepository вместо приведения типа
        Optional<ChildProfile> childOpt = childProfileRepository.findById(childId);

        if (childOpt.isEmpty()) {
            throw new RuntimeException("Child profile not found");
        }

        ChildProfile child = childOpt.get();
        String ageGroup = determineAgeGroup(child.getAge());
        List<Story> stories = storyRepository.findRecommendedStories(ageGroup);

        return stories.stream().map(story -> {
            Optional<com.qissa.model.ReadingProgress> progressOpt = readingProgressRepository.findByChildIdAndStoryId(childId, story.getId());
            boolean completed = progressOpt.map(readingProgress -> readingProgress.isCompleted()).orElse(false);
            Integer currentProgress = progressOpt.map(readingProgress -> readingProgress.getCurrentPosition()).orElse(0);

            return new StoryResponse(story, completed, currentProgress);
        }).collect(Collectors.toList());
    }

    public Story getStoryById(Long id) {
        return storyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Story not found"));
    }

    public Story saveStory(Story story) {
        return storyRepository.save(story);
    }

    public Story createStory(StoryRequest request, User author) {
        Story story = new Story(
                request.getTitle(),
                request.getContent(),
                request.getAgeGroup(),
                request.getGenre(),
                author
        );
        story.setLanguage(request.getLanguage());
        if (request.getTags() != null) {
            story.setTags(request.getTags());
        }

        return storyRepository.save(story);
    }

    public List<Story> getStoriesByAuthor(Long authorId) {
        return storyRepository.findByAuthorId(authorId);
    }

    private String determineAgeGroup(Integer age) {
        if (age == null) return "3-5";
        if (age <= 5) return "3-5";
        if (age <= 8) return "6-8";
        return "9-12";
    }
}