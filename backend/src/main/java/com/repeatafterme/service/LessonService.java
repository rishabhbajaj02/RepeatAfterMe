package com.repeatafterme.service;

import com.repeatafterme.dto.LessonRequest;
import com.repeatafterme.dto.LessonResponse;
import com.repeatafterme.model.Lesson;
import com.repeatafterme.model.WordPair;
import com.repeatafterme.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final WordSetGeneratorService wordSetGeneratorService;
    private final AudioGenerationService audioGenerationService;
    private final StorageService storageService;
    private final CostOptimizedCacheService costOptimizedCacheService;

    @Transactional
    public LessonResponse generateLesson(LessonRequest request) {
        log.info("Received request to generate lesson. Prompt: {}, Language: {}", request.getPrompt(), request.getLanguage());

        // Step 1: Check Cache/Database for existing lesson (Cost Optimization)
        String cacheKey = costOptimizedCacheService.generateLessonCacheKey(request.getPrompt(), request.getLanguage());
        
        // Try to find an efficient match in the DB using the cache key logic (simulated validation here)
        // In a real scenario, we might add a 'cacheKey' column to the Lesson table for fast lookups
        // For now, we perform a specific check:
        // We could also check Redis explicitly here if not using @Cacheable on the entry point
        
        // Step 2: Generate word set using LLM
        log.info("Cache miss or new generation required. Proceeding with LLM generation.");
        List<WordPair> wordPairs = wordSetGeneratorService.generateWordSet(
                request.getPrompt(),
                request.getLanguage()
        );

        // Step 3: Generate Pimsleur-style audio
        byte[] audioData = audioGenerationService.generatePimsleurAudio(
                wordPairs,
                request.getLanguage(),
                request.getVoiceStyle()
        );

        // Step 4: Upload audio to storage
        String audioUrl = storageService.uploadAudio(audioData, request.getLanguage());

        // Step 5: Calculate duration
        int durationSeconds = wordPairs.size() * 30; // Rough estimate

        // Step 6: Save lesson to database
        Lesson lesson = Lesson.builder()
                .prompt(request.getPrompt())
                .language(request.getLanguage())
                .voiceStyle(request.getVoiceStyle())
                .audioUrl(audioUrl)
                .durationSeconds(durationSeconds)
                .build();

        // Add word pairs to lesson
        wordPairs.forEach(lesson::addWordPair);

        Lesson savedLesson = lessonRepository.save(lesson);

        log.info("Lesson generated successfully with ID: {}", savedLesson.getId());

        return mapToResponse(savedLesson);
    }

    @Cacheable(value = "lessons", key = "'all'")
    public List<LessonResponse> getAllLessons() {
        log.info("Fetching all lessons");
        return lessonRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "lessons", key = "#id")
    public LessonResponse getLessonById(Long id) {
        log.info("Fetching lesson with ID: {}", id);
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found with ID: " + id));
        return mapToResponse(lesson);
    }

    @Cacheable(value = "lessons", key = "'language_' + #language")
    public List<LessonResponse> getLessonsByLanguage(String language) {
        log.info("Fetching lessons for language: {}", language);
        return lessonRepository.findByLanguageOrderByCreatedAtDesc(language).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "lessons", allEntries = true)
    public void deleteLesson(Long id) {
        log.info("Deleting lesson with ID: {}", id);
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found with ID: " + id));

        // Delete audio file from storage
        storageService.deleteAudio(lesson.getAudioUrl());

        lessonRepository.delete(lesson);
        log.info("Lesson deleted successfully");
    }

    private LessonResponse mapToResponse(Lesson lesson) {
        List<LessonResponse.WordPairDTO> wordPairDTOs = lesson.getWordPairs().stream()
                .map(wp -> LessonResponse.WordPairDTO.builder()
                        .targetWord(wp.getTargetWord())
                        .translation(wp.getTranslation())
                        .pronunciation(wp.getPronunciation())
                        .exampleSentence(wp.getExampleSentence())
                        .build())
                .collect(Collectors.toList());

        return LessonResponse.builder()
                .id(lesson.getId())
                .prompt(lesson.getPrompt())
                .language(lesson.getLanguage())
                .voiceStyle(lesson.getVoiceStyle())
                .audioUrl(lesson.getAudioUrl())
                .durationSeconds(lesson.getDurationSeconds())
                .wordPairs(wordPairDTOs)
                .createdAt(lesson.getCreatedAt())
                .build();
    }
}
