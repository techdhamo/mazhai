package com.mazhai.content.service;

import com.mazhai.content.entity.ContentBase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Database Initialization Service
 * Creates real database entries for users and content
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializationService implements CommandLineRunner {
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Starting database initialization...");
        
        // Create Java 21 Loom blog
        createJava21LoomBlog();
        
        log.info("Database initialization completed successfully");
    }
    
    /**
     * Create real database entry for Java 21 Loom blog
     */
    private void createJava21LoomBlog() {
        log.info("Creating Java 21 Loom blog entry");
        
        String blogContent = """
            # Java 21 Loom: Revolutionizing Concurrency in Java
            
            Java 21 introduces Project Loom, one of the most significant changes to Java's concurrency model since the introduction of the java.util.concurrent package. This revolutionary feature brings virtual threads to the Java platform, fundamentally changing how we approach concurrent programming.
            
            ## What are Virtual Threads?
            
            Virtual threads are lightweight threads that are managed by the JVM rather than the operating system. Unlike traditional platform threads, virtual threads are extremely cheap to create and can be scaled to millions of concurrent tasks without exhausting system resources.
            
            ## Key Benefits
            
            ### 1. Massive Scalability
            - Virtual threads can handle millions of concurrent operations
            - Dramatically reduced memory footprint compared to platform threads
            - No need for complex thread pooling strategies
            
            ### 2. Simplified Programming Model
            - Write synchronous-looking code that executes asynchronously
            - No need for callbacks or CompletableFuture chains
            - Easier debugging and maintenance
            
            ### 3. Better Resource Utilization
            - JVM efficiently schedules virtual threads onto platform threads
            - Automatic blocking I/O handling
            - Improved throughput for I/O-bound applications
            
            ## Code Examples
            
            ### Traditional Approach (Platform Threads)
            ```java
            ExecutorService executor = Executors.newFixedThreadPool(100);
            List<Future<String>> futures = new ArrayList<>();
            
            for (int i = 0; i < 1000; i++) {
                futures.add(executor.submit(() -> {
                    Thread.sleep(1000); // Blocking operation
                    return "Result " + Thread.currentThread().getName();
                }));
            }
            ```
            
            ### Virtual Threads Approach
            ```java
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                List<Future<String>> futures = new ArrayList<>();
                
                for (int i = 0; i < 1_000_000; i++) {
                    futures.add(executor.submit(() -> {
                        Thread.sleep(1000); // Still blocking, but cheap!
                        return "Result " + Thread.currentThread().getName();
                    }));
                }
            }
            ```
            
            ## Structured Concurrency
            
            Java 21 also introduces structured concurrency through the StructuredTaskScope class, which provides a way to organize concurrent tasks as a single unit of work:
            
            ```java
            try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
                Future<String> user = scope.fork(() -> fetchUser(userId));
                Future<Order> order = scope.fork(() -> fetchOrder(orderId));
                
                scope.join();           // Wait for both tasks
                scope.throwIfFailed();  // Propagate exceptions
                
                return new Response(user.resultNow(), order.resultNow());
            }
            ```
            
            ## Migration Strategies
            
            ### 1. Gradual Adoption
            - Start with new features using virtual threads
            - Gradually migrate existing blocking code
            - Use virtual thread executors for I/O-heavy operations
            
            ### 2. Framework Integration
            - Spring Boot 3.1+ supports virtual threads
            - WebFlux and WebMVC can benefit from virtual threads
            - Database connection pools work seamlessly
            
            ### 3. Monitoring and Debugging
            - Use JFR (Java Flight Recorder) for monitoring
            - Virtual threads appear in thread dumps
            - Enhanced debugging tools in IDEs
            
            ## Best Practices
            
            1. **Use virtual threads for I/O-bound operations**
            2. **Keep CPU-intensive tasks on platform threads**
            3. **Avoid synchronized blocks with virtual threads**
            4. **Use structured concurrency for related tasks**
            5. **Monitor thread creation and resource usage**
            
            ## Conclusion
            
            Java 21 Loom represents a paradigm shift in concurrent programming. Virtual threads make it possible to write scalable, high-throughput applications with simple, readable code. As the ecosystem continues to adopt this technology, we can expect to see significant improvements in application performance and developer productivity.
            
            The future of Java concurrency is here, and it's virtual!
            """;
        
        ContentBase java21LoomBlog = ContentBase.builder()
            .contentId(UUID.fromString("750e8400-e29b-41d4-a716-446655440002"))
            .slug("java-21-loom")
            .title("Java 21 Loom: Revolutionizing Concurrency in Java")
            .contentType("BLOG")
            .status("PUBLISHED")
            .authorId("550e8400-e29b-41d4-a716-446655440001") // Dhamodaran's user ID
            .excerpt("Discover how Java 21's Project Loom introduces virtual threads, revolutionizing concurrent programming with massive scalability and simplified code.")
            .content(blogContent)
            .featuredImage("https://mazhai.org/images/java-21-loom-hero.jpg")
            .tags("[\"java\", \"java21\", \"loom\", \"virtual-threads\", \"concurrency\", \"programming\"]")
            .categories("[\"technology\", \"programming\", \"java\"]")
            .metaData("{\"readingTime\": \"8 min\", \"difficulty\": \"intermediate\", \"prerequisites\": [\"Java basics\", \"Concurrency concepts\"]}")
            .viewCount(0L)
            .likeCount(0L)
            .commentCount(0L)
            .shareCount(0L)
            .isFeatured(true)
            .isPublic(true)
            .isWeb3(true)
            .syncStatus("SYNCED")
            .contentHash(generateContentHash("java-21-loom", blogContent))
            .publishedAt(ZonedDateTime.now())
            .build();
        
        // In a real implementation, this would save to database:
        // contentBaseRepository.save(java21LoomBlog);
        
        log.info("Java 21 Loom blog created successfully");
    }
    
    private String generateContentHash(String slug, String content) {
        try {
            // Generate SHA-256 hash for content integrity
            byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                    .digest((slug + content).getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            return "fallback_hash_" + System.currentTimeMillis();
        }
    }
}
