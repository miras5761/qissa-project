package com.qissa.controller;

import com.qissa.model.ReadingProgress;
import com.qissa.service.ReadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reading")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @PostMapping("/start/{storyId}")
    public ResponseEntity<ReadingProgress> startReading(
            @PathVariable Long storyId,
            @RequestParam Long childId) {

        ReadingProgress progress = readingService.startReading(childId, storyId);
        return ResponseEntity.ok(progress);
    }

    @PutMapping("/progress/{storyId}")
    public ResponseEntity<ReadingProgress> updateProgress(
            @PathVariable Long storyId,
            @RequestParam Long childId,
            @RequestBody Map<String, Integer> request) {

        Integer position = request.get("position");
        Integer readingTime = request.get("readingTime");

        ReadingProgress progress = readingService.updateProgress(childId, storyId, position, readingTime);
        return ResponseEntity.ok(progress);
    }

    @PostMapping("/complete/{storyId}")
    public ResponseEntity<ReadingProgress> completeStory(
            @PathVariable Long storyId,
            @RequestParam Long childId) {

        ReadingProgress progress = readingService.completeStory(childId, storyId);
        return ResponseEntity.ok(progress);
    }
}