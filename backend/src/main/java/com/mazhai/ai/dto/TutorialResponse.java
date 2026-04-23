package com.mazhai.ai.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TutorialResponse {
    private boolean success;
    private String title;
    private String description;
    private String content;
    private String[] sections;
    private String[] codeExamples;
    private String[] exercises;
    private String sources;
    private String estimatedTime;
    private String error;
}
