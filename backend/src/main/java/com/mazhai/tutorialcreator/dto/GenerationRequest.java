package com.mazhai.tutorialcreator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GenerationRequest {
    private String topic;
    private String domain;
    private String subdomain;
    private String difficulty;
    private String[] sources;
    private int pageCount;
    private boolean includeExamples;
    private boolean includeExercises;
}
