package com.repeatafterme.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * Service for caching lessons and audio to reduce TTS costs
 * 
 * Cost Optimization Strategy:
 * 1. Cache complete lessons by prompt hash
 * 2. Cache individual word audio
 * 3. Reuse cached audio across multiple lessons
 * 
 * Expected savings: 80-95% reduction in TTS costs
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CostOptimizedCacheService {

    /**
     * Generate a cache key from prompt and language
     * Same prompt + language = same cache key = reuse lesson
     * 
     * Example:
     * - "basic greetings" + "fr" -> same key every time
     * - Saves $0.52 per duplicate request
     */
    public String generateLessonCacheKey(String prompt, String language) {
        String normalized = normalizePrompt(prompt);
        String combined = normalized + "_" + language.toLowerCase();
        return DigestUtils.md5DigestAsHex(combined.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generate cache key for individual word audio
     * Allows reusing word audio across different lessons
     * 
     * Example:
     * - "Bonjour" appears in 50 lessons -> generated once, reused 49 times
     * - Saves ~$0.01 × 49 = $0.49 per common word
     */
    public String generateWordAudioCacheKey(String word, String language, String voiceStyle) {
        String normalized = word.toLowerCase().trim();
        String combined = normalized + "_" + language + "_" + (voiceStyle != null ? voiceStyle : "default");
        return DigestUtils.md5DigestAsHex(combined.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Normalize prompt to improve cache hit rate
     * 
     * Examples:
     * - "Basic Greetings" -> "basic greetings"
     * - "basic greetings!" -> "basic greetings"
     * - "  Basic   Greetings  " -> "basic greetings"
     */
    private String normalizePrompt(String prompt) {
        return prompt.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s]", "") // Remove punctuation
                .replaceAll("\\s+", " ");        // Normalize whitespace
    }

    /**
     * Check if a word is common enough to warrant permanent caching
     * Common words should never expire from cache
     */
    public boolean isCommonWord(String word, String language) {
        // TODO: Implement with database of common words
        // For now, simple heuristic: short words are often common
        return word.length() <= 6;
    }

    /**
     * Estimate cost savings from cache hit
     */
    public double calculateCostSavings(boolean cacheHit, boolean premiumVoice) {
        if (!cacheHit) {
            return 0.0;
        }
        
        // Cost per lesson generation
        double openAiCost = 0.09;
        double ttsCost = premiumVoice ? 0.43 : 0.11;
        
        return openAiCost + ttsCost;
    }

    /**
     * Log cache statistics for monitoring
     */
    public void logCacheStats(String operation, boolean cacheHit, double costSaved) {
        if (cacheHit) {
            log.info("Cache HIT for {}: Saved ${}", operation, String.format("%.2f", costSaved));
        } else {
            log.info("Cache MISS for {}: Will incur TTS costs", operation);
        }
    }
}
