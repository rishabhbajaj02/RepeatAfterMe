package com.repeatafterme.service;

import com.repeatafterme.model.WordPair;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for generating word sets using LLM (OpenAI GPT-4)
 * Implements Strategy Pattern for different LLM providers
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class WordSetGeneratorService {

    @Value("${openai.api-key}")
    private String openAiApiKey;

    @Value("${openai.model:gpt-4}")
    private String model;

    /**
     * Generate a word set based on user prompt and language
     * 
     * TODO: Implement actual OpenAI API integration
     * For now, returns mock data
     */
    public List<WordPair> generateWordSet(String prompt, String language) {
        log.info("Generating word set for prompt: '{}', language: {}", prompt, language);

        // TODO: Replace with actual OpenAI API call
        // Example prompt to GPT-4:
        // "Generate 10 French words and phrases for: {prompt}
        //  Return as JSON array with fields: targetWord, translation, pronunciation, exampleSentence"

        // Mock data for now
        List<WordPair> wordPairs = new ArrayList<>();
        
        if (language.equalsIgnoreCase("fr")) {
            wordPairs.add(WordPair.builder()
                    .targetWord("Bonjour")
                    .translation("Hello")
                    .pronunciation("bon-ZHOOR")
                    .exampleSentence("Bonjour, comment allez-vous?")
                    .build());
            
            wordPairs.add(WordPair.builder()
                    .targetWord("Merci")
                    .translation("Thank you")
                    .pronunciation("mehr-SEE")
                    .exampleSentence("Merci beaucoup!")
                    .build());
            
            wordPairs.add(WordPair.builder()
                    .targetWord("Au revoir")
                    .translation("Goodbye")
                    .pronunciation("oh ruh-VWAHR")
                    .exampleSentence("Au revoir, à bientôt!")
                    .build());
        }

        log.info("Generated {} word pairs", wordPairs.size());
        return wordPairs;
    }

    /**
     * Future method for using different LLM providers
     */
    private String buildPrompt(String userPrompt, String language, int wordCount) {
        return String.format(
                "Generate %d %s words and phrases for the following topic: %s\n\n" +
                "Return the response as a JSON array with the following structure:\n" +
                "[\n" +
                "  {\n" +
                "    \"targetWord\": \"word in %s\",\n" +
                "    \"translation\": \"English translation\",\n" +
                "    \"pronunciation\": \"phonetic pronunciation\",\n" +
                "    \"exampleSentence\": \"example sentence in %s\"\n" +
                "  }\n" +
                "]\n\n" +
                "Focus on practical, conversational vocabulary suitable for language learners.",
                wordCount, language, userPrompt, language, language
        );
    }
}
