package com.mazhai.ai.controller;

import com.mazhai.ai.dto.TutorialRequest;
import com.mazhai.ai.dto.TutorialResponse;
import com.mazhai.ai.service.TutorialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/tutorial")
@RequiredArgsConstructor
@Slf4j
public class TutorialController {

    private final TutorialService tutorialService;

    @PostMapping("/generate")
    public ResponseEntity<TutorialResponse> generateTutorial(@RequestBody TutorialRequest request) {
        log.info("Generating tutorial for topic: {} with complexity: {}", 
                request.getTopic(), request.getComplexity());
        
        try {
            TutorialResponse response = tutorialService.generateTutorial(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error generating tutorial", e);
            return ResponseEntity.badRequest()
                    .body(TutorialResponse.builder()
                            .success(false)
                            .error("Failed to generate tutorial: " + e.getMessage())
                            .build());
        }
    }

    @GetMapping("/sources")
    public ResponseEntity<?> getAvailableSources() {
        return ResponseEntity.ok(tutorialService.getAvailableSources());
    }

    @GetMapping("/templates")
    public ResponseEntity<?> getTutorialTemplates() {
        return ResponseEntity.ok(tutorialService.getTutorialTemplates());
    }
}
