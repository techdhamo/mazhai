package com.mazhai.tutorials.controller;

import com.mazhai.tutorials.dto.TutorialListResponse;
import com.mazhai.tutorials.dto.TutorialDetailResponse;
import com.mazhai.tutorials.service.TutorialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tutorials")
@RequiredArgsConstructor
@Slf4j
public class TutorialController {

    private final TutorialService tutorialService;

    @GetMapping
    public ResponseEntity<Page<TutorialListResponse>> getTutorials(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String domain,
            @RequestParam(required = false) String subdomain,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String search) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<TutorialListResponse> tutorials = tutorialService.getTutorials(
            pageable, domain, subdomain, difficulty, search);
        
        return ResponseEntity.ok(tutorials);
    }

    @GetMapping("/{slug}")
    public ResponseEntity<TutorialDetailResponse> getTutorial(@PathVariable String slug) {
        TutorialDetailResponse tutorial = tutorialService.getTutorialBySlug(slug);
        
        if (tutorial == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Increment view count
        tutorialService.incrementViewCount(slug);
        
        return ResponseEntity.ok(tutorial);
    }

    @GetMapping("/{slug}/pages/{pageNumber}")
    public ResponseEntity<?> getTutorialPage(
            @PathVariable String slug,
            @PathVariable int pageNumber) {
        
        return ResponseEntity.ok(tutorialService.getTutorialPage(slug, pageNumber));
    }

    @GetMapping("/domains")
    public ResponseEntity<?> getDomains() {
        return ResponseEntity.ok(tutorialService.getAllDomains());
    }

    @GetMapping("/domains/{domainName}/subdomains")
    public ResponseEntity<?> getSubdomains(@PathVariable String domainName) {
        return ResponseEntity.ok(tutorialService.getSubdomainsByDomain(domainName));
    }

    @GetMapping("/popular")
    public ResponseEntity<?> getPopularTutorials(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(tutorialService.getPopularTutorials(limit));
    }

    @GetMapping("/trending")
    public ResponseEntity<?> getTrendingTutorials(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(tutorialService.getTrendingTutorials(limit));
    }

    @PostMapping("/{slug}/like")
    public ResponseEntity<?> likeTutorial(@PathVariable String slug) {
        tutorialService.likeTutorial(slug);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{slug}/bookmark")
    public ResponseEntity<?> bookmarkTutorial(@PathVariable String slug) {
        // TODO: Implement bookmark functionality with user authentication
        return ResponseEntity.ok().build();
    }
}
