package com.repeatafterme.controller;

import com.repeatafterme.dto.LessonRequest;
import com.repeatafterme.dto.LessonResponse;
import com.repeatafterme.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for lesson operations
 * Implements MVC pattern
 */
@RestController
@RequestMapping("/api/v1/lessons")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // Configure appropriately for production
public class LessonController {

    private final LessonService lessonService;

    /**
     * Generate a new lesson
     * POST /api/v1/lessons/generate
     */
    @PostMapping("/generate")
    public ResponseEntity<LessonResponse> generateLesson(@Valid @RequestBody LessonRequest request) {
        log.info("Received request to generate lesson: {}", request);
        LessonResponse response = lessonService.generateLesson(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all lessons
     * GET /api/v1/lessons
     */
    @GetMapping
    public ResponseEntity<List<LessonResponse>> getAllLessons() {
        log.info("Received request to get all lessons");
        List<LessonResponse> lessons = lessonService.getAllLessons();
        return ResponseEntity.ok(lessons);
    }

    /**
     * Get lesson by ID
     * GET /api/v1/lessons/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<LessonResponse> getLessonById(@PathVariable Long id) {
        log.info("Received request to get lesson with ID: {}", id);
        LessonResponse lesson = lessonService.getLessonById(id);
        return ResponseEntity.ok(lesson);
    }

    /**
     * Get lessons by language
     * GET /api/v1/lessons/language/{language}
     */
    @GetMapping("/language/{language}")
    public ResponseEntity<List<LessonResponse>> getLessonsByLanguage(@PathVariable String language) {
        log.info("Received request to get lessons for language: {}", language);
        List<LessonResponse> lessons = lessonService.getLessonsByLanguage(language);
        return ResponseEntity.ok(lessons);
    }

    /**
     * Delete a lesson
     * DELETE /api/v1/lessons/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        log.info("Received request to delete lesson with ID: {}", id);
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Health check endpoint
     * GET /api/v1/lessons/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Lesson service is running");
    }
}
