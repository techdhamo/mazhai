package com.mazhai.ai.service;

import com.mazhai.ai.dto.TutorialRequest;
import com.mazhai.ai.dto.TutorialResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class TutorialService {

    private final RestTemplate restTemplate;
    private static final String OLLAMA_URL = "http://localhost:11434";

    public TutorialService() {
        this.restTemplate = new RestTemplate();
    }

    public TutorialResponse generateTutorial(TutorialRequest request) {
        try {
            String prompt = buildTutorialPrompt(request);
            String aiResponse = callOllama(prompt);
            
            return parseTutorialResponse(aiResponse, request);
        } catch (Exception e) {
            log.error("Error generating tutorial", e);
            return TutorialResponse.builder()
                    .success(false)
                    .error("Failed to generate tutorial: " + e.getMessage())
                    .build();
        }
    }

    private String buildTutorialPrompt(TutorialRequest request) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("You are an expert programming tutorial writer. Create a comprehensive tutorial about '")
              .append(request.getTopic())
              .append("' for ")
              .append(request.getComplexity().toLowerCase())
              .append(" level developers using ")
              .append(request.getLanguage())
              .append(".\n\n");

        if (request.getSources() != null && request.getSources().length > 0) {
            prompt.append("Base the tutorial on these trusted sources: ")
                  .append(String.join(", ", request.getSources()))
                  .append(".\n");
        }

        if (request.getFocusArea() != null && !request.getFocusArea().isEmpty()) {
            prompt.append("Focus specifically on: ").append(request.getFocusArea()).append(".\n");
        }

        prompt.append("Requirements:\n")
              .append("- Create a clear, structured tutorial\n")
              .append("- Include practical code examples\n")
              .append("- Add exercises for practice\n")
              .append("- Use proper documentation references\n")
              .append("- Make it engaging and educational\n");

        if (request.getMaxSections() > 0) {
            prompt.append("- Limit to ").append(request.getMaxSections()).append(" main sections\n");
        }

        if (request.getCustomPrompt() != null && !request.getCustomPrompt().isEmpty()) {
            prompt.append("Additional requirements: ").append(request.getCustomPrompt()).append("\n");
        }

        prompt.append("\nFormat the response as JSON with these fields:\n")
              .append("{\n")
              .append("  \"title\": \"Tutorial Title\",\n")
              .append("  \"description\": \"Brief description\",\n")
              .append("  \"content\": \"Full tutorial content with sections\",\n")
              .append("  \"sections\": [\"Section 1\", \"Section 2\", ...],\n")
              .append("  \"codeExamples\": [\"Example 1\", \"Example 2\", ...],\n")
              .append("  \"exercises\": [\"Exercise 1\", \"Exercise 2\", ...],\n")
              .append("  \"estimatedTime\": \"30 minutes\"\n")
              .append("}");

        return prompt.toString();
    }

    private String callOllama(String prompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama2");
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // For now, return a mock response until Ollama is properly set up
            return generateMockTutorialResponse(prompt);
            
            // Uncomment when Ollama is available:
            // return restTemplate.postForObject(OLLAMA_URL + "/api/generate", entity, String.class);
        } catch (Exception e) {
            log.warn("Ollama not available, using mock response");
            return generateMockTutorialResponse(prompt);
        }
    }

    private String generateMockTutorialResponse(String prompt) {
        String mockResponse = "{\n" +
                "  \"title\": \"Java Tutorial: Getting Started\",\n" +
                "  \"description\": \"A comprehensive guide to Java programming basics\",\n" +
                "  \"content\": \"# Java Tutorial\\n\\n## Introduction\\nJava is a powerful programming language...\\n\\n## Basic Syntax\\nHere are the fundamentals...\",\n" +
                "  \"sections\": [\"Introduction\", \"Basic Syntax\", \"Data Types\", \"Control Flow\"],\n" +
                "  \"codeExamples\": [\"public class HelloWorld { ... }\", \"int x = 10;\"],\n" +
                "  \"exercises\": [\"Write a Hello World program\", \"Create a simple calculator\"],\n" +
                "  \"estimatedTime\": \"45 minutes\"\n" +
                "}";
        return mockResponse;
    }

    private TutorialResponse parseTutorialResponse(String aiResponse, TutorialRequest request) {
        try {
            // Simple JSON parsing - in production, use proper JSON parser
            String title = extractField(aiResponse, "title");
            String description = extractField(aiResponse, "description");
            String content = extractField(aiResponse, "content");
            String estimatedTime = extractField(aiResponse, "estimatedTime");

            return TutorialResponse.builder()
                    .success(true)
                    .title(title != null ? title : request.getTopic() + " Tutorial")
                    .description(description != null ? description : "Learn " + request.getTopic())
                    .content(content != null ? content : aiResponse)
                    .estimatedTime(estimatedTime != null ? estimatedTime : "30 minutes")
                    .sources(request.getSources() != null ? String.join(", ", request.getSources()) : "Official Documentation")
                    .build();
        } catch (Exception e) {
            log.error("Error parsing AI response", e);
            return TutorialResponse.builder()
                    .success(true)
                    .title(request.getTopic() + " Tutorial")
                    .description("Learn " + request.getTopic())
                    .content(aiResponse)
                    .estimatedTime("30 minutes")
                    .build();
        }
    }

    private String extractField(String json, String field) {
        String pattern = "\"" + field + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    public List<Map<String, String>> getAvailableSources() {
        return Arrays.asList(
            Map.of("id", "java-official", "name", "Java Official Documentation", "type", "official"),
            Map.of("id", "spring-docs", "name", "Spring Framework Documentation", "type", "official"),
            Map.of("id", "oracle-tutorials", "name", "Oracle Java Tutorials", "type", "official"),
            Map.of("id", "baeldung", "name", "Baeldung Java Guides", "type", "community"),
            Map.of("id", "stackoverflow", "name", "Stack Overflow Top Answers", "type", "community")
        );
    }

    public List<Map<String, String>> getTutorialTemplates() {
        return Arrays.asList(
            Map.of("id", "getting-started", "name", "Getting Started Guide", "sections", "5"),
            Map.of("id", "deep-dive", "name", "Deep Dive Tutorial", "sections", "8"),
            Map.of("id", "quick-reference", "name", "Quick Reference", "sections", "3"),
            Map.of("id", "hands-on-workshop", "name", "Hands-on Workshop", "sections", "6")
        );
    }
}
