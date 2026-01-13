package com.repeatafterme.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonResponse {

    private Long id;
    private String prompt;
    private String language;
    private String voiceStyle;
    private String audioUrl;
    private Integer durationSeconds;
    private List<WordPairDTO> wordPairs;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WordPairDTO {
        private String targetWord;
        private String translation;
        private String pronunciation;
        private String exampleSentence;
    }
}
