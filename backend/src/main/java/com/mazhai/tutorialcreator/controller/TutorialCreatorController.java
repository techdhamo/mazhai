package com.mazhai.tutorialcreator.controller;

import com.mazhai.tutorialcreator.dto.CrawlRequest;
import com.mazhai.tutorialcreator.dto.GenerationRequest;
import com.mazhai.tutorialcreator.service.TutorialCreatorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tutorial-creator")
@RequiredArgsConstructor
@Slf4j
public class TutorialCreatorController {

    private final TutorialCreatorService tutorialCreatorService;

    @PostMapping("/crawl")
    public ResponseEntity<?> startCrawling(@RequestBody CrawlRequest request) {
        log.info("Starting crawling for domain: {} with depth: {}", 
                request.getDomain(), request.getDepth());
        
        try {
            String taskId = tutorialCreatorService.startCrawling(request);
            return ResponseEntity.ok(Map.of("taskId", taskId, "status", "started"));
        } catch (Exception e) {
            log.error("Error starting crawling", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to start crawling: " + e.getMessage()));
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateTutorial(@RequestBody GenerationRequest request) {
        log.info("Generating tutorial for: {} in domain: {}", 
                request.getTopic(), request.getDomain());
        
        try {
            String tutorialId = tutorialCreatorService.generateTutorial(request);
            return ResponseEntity.ok(Map.of("tutorialId", tutorialId, "status", "generating"));
        } catch (Exception e) {
            log.error("Error generating tutorial", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to generate tutorial: " + e.getMessage()));
        }
    }

    @GetMapping("/status/{taskId}")
    public ResponseEntity<?> getTaskStatus(@PathVariable String taskId) {
        return ResponseEntity.ok(tutorialCreatorService.getTaskStatus(taskId));
    }

    @GetMapping("/domains")
    public ResponseEntity<?> getAvailableDomains() {
        return ResponseEntity.ok(tutorialCreatorService.getAvailableDomains());
    }

    @GetMapping("/sources/{domain}")
    public ResponseEntity<?> getTrustedSources(@PathVariable String domain) {
        return ResponseEntity.ok(tutorialCreatorService.getTrustedSources(domain));
    }

    @PostMapping("/batch-generate")
    public ResponseEntity<?> batchGenerateTutorials(@RequestBody Map<String, Object> request) {
        String domain = (String) request.get("domain");
        Integer count = (Integer) request.getOrDefault("count", 10);
        
        try {
            String batchId = tutorialCreatorService.batchGenerateTutorials(domain, count);
            return ResponseEntity.ok(Map.of("batchId", batchId, "status", "started"));
        } catch (Exception e) {
            log.error("Error starting batch generation", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Failed to start batch generation: " + e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getGenerationStats() {
        return ResponseEntity.ok(tutorialCreatorService.getGenerationStats());
    }

    @PostMapping("/stop/{taskId}")
    public ResponseEntity<?> stopTask(@PathVariable String taskId) {
        tutorialCreatorService.stopTask(taskId);
        return ResponseEntity.ok(Map.of("status", "stopped"));
    }
}
