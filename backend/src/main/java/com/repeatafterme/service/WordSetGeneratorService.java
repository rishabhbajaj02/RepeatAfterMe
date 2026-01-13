package com.repeatafterme.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.repeatafterme.model.WordPair;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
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

    private final ObjectMapper objectMapper;

    /**
     * Generate a word set based on user prompt and language
     */
    public List<WordPair> generateWordSet(String prompt, String language) {
        log.info("Generating word set for prompt: '{}', language: {}", prompt, language);

        if (openAiApiKey == null || openAiApiKey.trim().isEmpty() || "your_openai_api_key".equals(openAiApiKey)) {
            log.warn("OpenAI API key is missing or invalid. Returning mock data.");
            return generateMockData(language);
        }

        try {
            OpenAiService service = new OpenAiService(openAiApiKey, Duration.ofSeconds(60));
            
            String systemPrompt = "You are a helpful language teacher assistant. " +
                    "Generate a list of vocabulary and phrases for language learning. " +
                    "Return ONLY valid JSON array. No markdown formatting, no explanations.";
            
            String userPrompt = buildPrompt(prompt, language, 10);

            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new ChatMessage(ChatMessageRole.SYSTEM.value(), systemPrompt));
            messages.add(new ChatMessage(ChatMessageRole.USER.value(), userPrompt));

            ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(messages)
                    .temperature(0.7)
                    .maxTokens(2000)
                    .build();

            ChatCompletionResult result = service.createChatCompletion(chatCompletionRequest);
            String content = result.getChoices().get(0).getMessage().getContent();
            
            // Clean up content if it contains markdown code blocks
            if (content.startsWith("```json")) {
                content = content.replace("```json", "").replace("```", "");
            } else if (content.startsWith("```")) {
                content = content.replace("```", "");
            }
            content = content.trim();

            List<WordPair> wordPairs = objectMapper.readValue(content, new TypeReference<List<WordPair>>() {});
            log.info("Successfully generated {} word pairs from OpenAI", wordPairs.size());
            return wordPairs;

        } catch (Exception e) {
            log.error("Failed to generate word set from OpenAI: {}", e.getMessage(), e);
            log.info("Falling back to mock data");
            return generateMockData(language);
        }
    }

    private List<WordPair> generateMockData(String language) {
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
        } else {
             wordPairs.add(WordPair.builder()
                    .targetWord("Test Word")
                    .translation("Test Translation")
                    .pronunciation("test")
                    .exampleSentence("This is a test.")
                    .build());
        }
        return wordPairs;
    }

    private String buildPrompt(String userPrompt, String language, int wordCount) {
        return String.format(
                "Generate %d %s words and phrases for the following topic: '%s'.\n\n" +
                "Requirements:\n" +
                "1. Focus on practical, conversational vocabulary.\n" +
                "2. Include 'targetWord' (in %s), 'translation' (in English), 'pronunciation' (phonetic), and 'exampleSentence' (in %s).\n" +
                "3. Ensure the JSON property names match exactly.\n\n" +
                "Return the response as a JSON array with the following structure:\n" +
                "[\n" +
                "  {\n" +
                "    \"targetWord\": \"string\",\n" +
                "    \"translation\": \"string\",\n" +
                "    \"pronunciation\": \"string\",\n" +
                "    \"exampleSentence\": \"string\"\n" +
                "  }\n" +
                "]",
                wordCount, language, userPrompt, language, language
        );
    }
}
