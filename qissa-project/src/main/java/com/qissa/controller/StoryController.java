package com.qissa.controller;

import com.qissa.dto.StoryRequest;
import com.qissa.dto.StoryResponse;
import com.qissa.model.Story;
import com.qissa.model.User;
import com.qissa.service.StoryService;
import com.qissa.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stories")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<StoryResponse>> getStories(
            @RequestParam(required = false) String ageGroup,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Integer maxDuration,
            @AuthenticationPrincipal User user) {

        Long childId = user.getRole() == User.UserRole.CHILD ? user.getId() : null;

        List<StoryResponse> stories = storyService.getFilteredStories(
                ageGroup, genre, language, maxDuration, childId
        );

        return ResponseEntity.ok(stories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoryResponse> getStory(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {

        Story story = storyService.getStoryById(id);
        Long childId = user.getRole() == User.UserRole.CHILD ? user.getId() : null;

        boolean completed = false;
        Integer progress = 0;

        // Здесь должна быть логика получения прогресса
        StoryResponse response = new StoryResponse(story, completed, progress);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/recommended")
    public ResponseEntity<List<StoryResponse>> getRecommendedStories(@AuthenticationPrincipal User user) {
        if (user.getRole() != User.UserRole.CHILD) {
            throw new RuntimeException("This endpoint is for children only");
        }

        List<StoryResponse> stories = storyService.getRecommendedStories(user.getId());
        return ResponseEntity.ok(stories);
    }

    @PostMapping
    public ResponseEntity<Story> createStory(
            @RequestBody StoryRequest request,
            @AuthenticationPrincipal User user) {

        if (user.getRole() != User.UserRole.AUTHOR) {
            throw new RuntimeException("Only authors can create stories");
        }

        Story story = storyService.createStory(request, user);
        return ResponseEntity.ok(story);
    }

    @GetMapping("/my-stories")
    public ResponseEntity<List<Story>> getMyStories(@AuthenticationPrincipal User user) {
        if (user.getRole() != User.UserRole.AUTHOR) {
            throw new RuntimeException("Only authors can view their stories");
        }

        List<Story> stories = storyService.getStoriesByAuthor(user.getId());
        return ResponseEntity.ok(stories);
    }
}