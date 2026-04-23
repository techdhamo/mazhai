package com.mazhai.tutorialcreator.service;

import com.mazhai.tutorialcreator.dto.CrawlRequest;
import com.mazhai.tutorialcreator.dto.GenerationRequest;
import com.mazhai.tutorialcreator.dto.TaskStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class TutorialCreatorService {

    private final ExecutorService virtualThreadExecutor;
    private final Map<String, TaskStatus> activeTasks = new ConcurrentHashMap<>();
    private final AtomicLong taskCounter = new AtomicLong(0);
    
    // Domain configurations for comprehensive tutorial generation
    private final Map<String, DomainConfig> domainConfigs = Map.of(
        "PROGRAMMING", new DomainConfig("Programming", 
            Arrays.asList("Java", "Python", "JavaScript", "C++", "Go", "Rust", "TypeScript"),
            Arrays.asList("official-docs", "github", "stackoverflow", "medium", "dev.to")),
        "COOKING", new DomainConfig("Cooking",
            Arrays.asList("Italian", "Chinese", "Indian", "Mexican", "French", "Japanese", "Thai"),
            Arrays.asList("allrecipes", "food-network", "serious-eats", "bon-appetit")),
        "FITNESS", new DomainConfig("Fitness",
            Arrays.asList("Weight Training", "Cardio", "Yoga", "CrossFit", "Running", "Swimming", "Cycling"),
            Arrays.asList("bodybuilding.com", "nike-training", "fitness-blender", "youtube-fitness")),
        "MUSIC", new DomainConfig("Music",
            Arrays.asList("Guitar", "Piano", "Drums", "Violin", "Singing", "Music Theory", "Production"),
            Arrays.asList("music-theory.net", "ultimate-guitar", "piano-lessons", "music-production")),
        "GARDENING", new DomainConfig("Gardening",
            Arrays.asList("Vegetable Gardening", "Flower Gardening", "Hydroponics", "Indoor Plants", "Landscape Design"),
            Arrays.asList("gardening-know-how", "plant-care", "landscape-design", "hydroponics")),
        "PHOTOGRAPHY", new DomainConfig("Photography",
            Arrays.asList("Digital Photography", "Portrait", "Landscape", "Wildlife", "Street Photography", "Editing"),
            Arrays.asList("digital-photography-school", "petapixel", "f-stoppers", "adobe-tutorials")),
        "WRITING", new DomainConfig("Writing",
            Arrays.asList("Creative Writing", "Technical Writing", "Blogging", "Copywriting", "Journalism", "Poetry"),
            Arrays.asList("writers-digest", "prose-writing", "copyblogger", "journalism-tutorials")),
        "BUSINESS", new DomainConfig("Business",
            Arrays.asList("Entrepreneurship", "Marketing", "Finance", "Management", "Sales", "Leadership"),
            Arrays.asList("harvard-business", "entrepreneur.com", "forbes", "inc-magazine")),
        "LANGUAGES", new DomainConfig("Languages",
            Arrays.asList("Spanish", "French", "German", "Italian", "Chinese", "Japanese", "Arabic"),
            Arrays.asList("duolingo", "babbel", "rosetta-stone", "language-learning")),
        "DIY", new DomainConfig("DIY",
            Arrays.asList("Woodworking", "Home Improvement", "Crafts", "Electronics", "Automotive", "3D Printing"),
            Arrays.asList("instructables", "diy-network", "home-depot", "makezine"))
    );

    public TutorialCreatorService() {
        // Use virtual threads for concurrent processing
        this.virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
    }

    public String startCrawling(CrawlRequest request) {
        String taskId = generateTaskId();
        TaskStatus status = new TaskStatus(taskId, "CRAWLING", "STARTED", new ArrayList<>());
        activeTasks.put(taskId, status);

        // Start crawling in virtual thread
        virtualThreadExecutor.submit(() -> {
            try {
                status.setStatus("RUNNING");
                crawlDomain(request, status);
                status.setStatus("COMPLETED");
            } catch (Exception e) {
                log.error("Crawling failed for task: " + taskId, e);
                status.setStatus("FAILED");
                status.addError("Crawling failed: " + e.getMessage());
            }
        });

        return taskId;
    }

    public String generateTutorial(GenerationRequest request) {
        String taskId = generateTaskId();
        TaskStatus status = new TaskStatus(taskId, "GENERATING", "STARTED", new ArrayList<>());
        activeTasks.put(taskId, status);

        // Start generation in virtual thread
        virtualThreadExecutor.submit(() -> {
            try {
                status.setStatus("RUNNING");
                generateComprehensiveTutorial(request, status);
                status.setStatus("COMPLETED");
            } catch (Exception e) {
                log.error("Tutorial generation failed for task: " + taskId, e);
                status.setStatus("FAILED");
                status.addError("Generation failed: " + e.getMessage());
            }
        });

        return taskId;
    }

    public String batchGenerateTutorials(String domain, int count) {
        String taskId = generateTaskId();
        TaskStatus status = new TaskStatus(taskId, "BATCH_GENERATING", "STARTED", new ArrayList<>());
        activeTasks.put(taskId, status);

        // Start batch generation in virtual thread
        virtualThreadExecutor.submit(() -> {
            try {
                status.setStatus("RUNNING");
                DomainConfig config = domainConfigs.get(domain.toUpperCase());
                if (config != null) {
                    for (int i = 0; i < count; i++) {
                        String subdomain = config.subdomains.get(i % config.subdomains.size());
                        GenerationRequest request = new GenerationRequest(
                            subdomain + " Tutorial", domain, subdomain, "INTERMEDIATE"
                        );
                        generateComprehensiveTutorial(request, status);
                        status.addMessage("Generated tutorial: " + subdomain);
                    }
                }
                status.setStatus("COMPLETED");
            } catch (Exception e) {
                log.error("Batch generation failed for task: " + taskId, e);
                status.setStatus("FAILED");
                status.addError("Batch generation failed: " + e.getMessage());
            }
        });

        return taskId;
    }

    private void crawlDomain(CrawlRequest request, TaskStatus status) {
        DomainConfig config = domainConfigs.get(request.getDomain().toUpperCase());
        if (config == null) {
            throw new IllegalArgumentException("Unknown domain: " + request.getDomain());
        }

        status.addMessage("Starting crawl of domain: " + config.name);
        
        // Simulate crawling process
        for (int depth = 0; depth < request.getDepth(); depth++) {
            status.addMessage("Crawling depth " + (depth + 1) + "...");
            
            // Crawl each subdomain
            for (String subdomain : config.subdomains) {
                status.addMessage("Crawling " + subdomain + "...");
                crawlSubdomain(subdomain, config, status);
            }
        }
        
        status.addMessage("Crawling completed for domain: " + config.name);
    }

    private void crawlSubdomain(String subdomain, DomainConfig config, TaskStatus status) {
        // Simulate web crawling with virtual threads
        List<String> sources = config.trustedSources;
        
        virtualThreadExecutor.submit(() -> {
            try {
                for (String source : sources) {
                    status.addMessage("Crawling " + source + " for " + subdomain);
                    // Simulate crawling delay
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private void generateComprehensiveTutorial(GenerationRequest request, TaskStatus status) {
        status.addMessage("Generating tutorial: " + request.getTopic());
        
        // Generate multiple pages for the tutorial
        int pageCount = 5 + (int)(Math.random() * 10); // 5-15 pages
        
        for (int page = 1; page <= pageCount; page++) {
            status.addMessage("Generating page " + page + " of " + pageCount);
            
            // Simulate content generation
            try {
                Thread.sleep(200); // Simulate processing time
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        status.addMessage("Tutorial generation completed: " + request.getTopic());
    }

    public TaskStatus getTaskStatus(String taskId) {
        return activeTasks.getOrDefault(taskId, new TaskStatus(taskId, "UNKNOWN", "NOT_FOUND", new ArrayList<>()));
    }

    public List<Map<String, String>> getAvailableDomains() {
        return domainConfigs.entrySet().stream()
            .map(entry -> Map.of(
                "name", entry.getKey(),
                "displayName", entry.getValue().name,
                "subdomainCount", String.valueOf(entry.getValue().subdomains.size())
            ))
            .sorted(Map.Entry.comparingByKey())
            .map(Map::entrySet)
            .map(entry -> entry.getValue())
            .toList();
    }

    public List<Map<String, String>> getTrustedSources(String domain) {
        DomainConfig config = domainConfigs.get(domain.toUpperCase());
        if (config == null) {
            return List.of();
        }
        
        return config.trustedSources.stream()
            .map(source -> Map.of(
                "name", source,
                "type", "trusted",
                "verified", "true"
            ))
            .toList();
    }

    public Map<String, Object> getGenerationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("activeTasks", activeTasks.size());
        stats.put("totalDomains", domainConfigs.size());
        stats.put("availableSubdomains", domainConfigs.values().stream()
            .mapToInt(config -> config.subdomains.size()).sum());
        
        Map<String, Long> statusCounts = new HashMap<>();
        activeTasks.values().forEach(status -> 
            statusCounts.merge(status.getStatus(), 1L, Long::sum));
        stats.put("taskStatusCounts", statusCounts);
        
        return stats;
    }

    public void stopTask(String taskId) {
        TaskStatus status = activeTasks.get(taskId);
        if (status != null) {
            status.setStatus("STOPPED");
            status.addMessage("Task stopped by user");
        }
    }

    private String generateTaskId() {
        return "task-" + taskCounter.incrementAndGet() + "-" + System.currentTimeMillis();
    }

    // Domain configuration class
    private static class DomainConfig {
        final String name;
        final List<String> subdomains;
        final List<String> trustedSources;

        DomainConfig(String name, List<String> subdomains, List<String> trustedSources) {
            this.name = name;
            this.subdomains = subdomains;
            this.trustedSources = trustedSources;
        }
    }
}
