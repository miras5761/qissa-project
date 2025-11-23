package com.qissa.controller;

import com.qissa.dto.AIStoryRequest;
import com.qissa.model.Story;
import com.qissa.service.AIStoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIStoryService aiService;

    @PostMapping("/generate-story")
    public ResponseEntity<Story> generateStory(@RequestBody AIStoryRequest request) {
        Story generatedStory = aiService.generateStory(request);
        return ResponseEntity.ok(generatedStory);
    }
}