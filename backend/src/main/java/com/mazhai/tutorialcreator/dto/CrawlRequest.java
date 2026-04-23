package com.mazhai.tutorialcreator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CrawlRequest {
    private String domain;
    private int depth;
    private String[] sources;
    private boolean followLinks;
    private int maxPages;
}
