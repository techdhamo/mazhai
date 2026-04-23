package com.mazhai.ai.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TutorialRequest {
    private String topic;
    private String complexity; // BEGINNER, INTERMEDIATE, ADVANCED
    private String language; // JAVA, PYTHON, JAVASCRIPT, etc.
    private String[] sources; // Trusted sources to use
    private String focusArea; // Specific area to focus on
    private boolean includeCodeExamples;
    private boolean includeExercises;
    private int maxSections;
    private String customPrompt;
}
