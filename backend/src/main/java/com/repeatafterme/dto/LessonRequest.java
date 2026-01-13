package com.repeatafterme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonRequest {

    @NotBlank(message = "Prompt is required")
    @Size(min = 10, max = 1000, message = "Prompt must be between 10 and 1000 characters")
    private String prompt;

    @NotBlank(message = "Language is required")
    @Size(min = 2, max = 10, message = "Language code must be between 2 and 10 characters")
    private String language;

    @Size(max = 50, message = "Voice style must not exceed 50 characters")
    private String voiceStyle;
}
