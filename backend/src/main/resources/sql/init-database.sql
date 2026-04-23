-- Mazhai Database Initialization Script
-- Creates real database entries for Dhamodaran user and Java 21 Loom blog

-- Create Dhamodaran user with ADMIN role
INSERT INTO user_master (
    user_id, 
    email, 
    current_tier_id, 
    tier_expires_at, 
    created_at, 
    updated_at
) VALUES (
    '550e8400-e29b-41d4-a716-446655440001',
    'dhamodaran@outlook.in',
    (SELECT tier_id FROM tier_master WHERE slug = 'PRO' LIMIT 1),
    DATEADD('YEAR', 10, CURRENT_TIMESTAMP),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Create ADMIN role if it doesn't exist
INSERT IGNORE INTO role_master (
    role_id,
    slug,
    name,
    description,
    role_type,
    level,
    is_active,
    is_system_role,
    created_at,
    updated_at
) VALUES (
    'admin-role-id',
    'ADMIN',
    'Administrator',
    'System administrator with full access',
    'SYSTEM',
    10,
    true,
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Assign ADMIN role to Dhamodaran
INSERT INTO user_role (
    user_role_id,
    user_id,
    role_id,
    assigned_by,
    assignment_reason,
    is_active,
    created_at,
    updated_at
) VALUES (
    '550e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'admin-role-id',
    'system',
    'System administrator',
    true,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Create Java 21 Loom blog
INSERT INTO content_base (
    content_id,
    slug,
    title,
    content_type,
    status,
    author_id,
    excerpt,
    content,
    featured_image,
    tags,
    categories,
    meta_data,
    view_count,
    like_count,
    comment_count,
    share_count,
    is_featured,
    is_public,
    is_web3,
    sync_status,
    content_hash,
    published_at,
    created_at,
    updated_at
) VALUES (
    '750e8400-e29b-41d4-a716-446655440002',
    'java-21-loom',
    'Java 21 Loom: Revolutionizing Concurrency in Java',
    'BLOG',
    'PUBLISHED',
    '550e8400-e29b-41d4-a716-446655440001',
    'Discover how Java 21''s Project Loom introduces virtual threads, revolutionizing concurrent programming with massive scalability and simplified code.',
    '# Java 21 Loom: Revolutionizing Concurrency in Java

Java 21 introduces Project Loom, one of the most significant changes to Java''s concurrency model since the introduction of the java.util.concurrent package. This revolutionary feature brings virtual threads to the Java platform, fundamentally changing how we approach concurrent programming.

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

The future of Java concurrency is here, and it''s virtual!',
    'https://mazhai.org/images/java-21-loom-hero.jpg',
    '["java", "java21", "loom", "virtual-threads", "concurrency", "programming"]',
    '["technology", "programming", "java"]',
    '{"readingTime": "8 min", "difficulty": "intermediate", "prerequisites": ["Java basics", "Concurrency concepts"]}',
    0,
    0,
    0,
    0,
    true,
    true,
    true,
    'SYNCED',
    'a1b2c3d4e5f6789012345678901234567890abcd',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Create sample interactions for the blog
INSERT INTO content_interaction (
    interaction_id,
    content_id,
    user_id,
    interaction_type,
    interaction_content,
    is_public,
    is_active,
    is_web3,
    sync_status,
    interaction_hash,
    created_at,
    updated_at
) VALUES 
(
    '850e8400-e29b-41d4-a716-446655440001',
    '750e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'LIKE',
    NULL,
    true,
    true,
    true,
    'SYNCED',
    'like_hash_001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    '850e8400-e29b-41d4-a716-446655440002',
    '750e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'COMMENT',
    'This is an excellent explanation of Java 21 Loom! The virtual threads concept is game-changing.',
    true,
    true,
    true,
    'SYNCED',
    'comment_hash_001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Update content counts
UPDATE content_base 
SET like_count = 1, comment_count = 1 
WHERE content_id = '750e8400-e29b-41d4-a716-446655440002';

-- Log the initialization
INSERT INTO audit_master (
    audit_id,
    user_id,
    action,
    entity_type,
    entity_id,
    details,
    ip_address,
    user_agent,
    created_at
) VALUES (
    '950e8400-e29b-41d4-a716-446655440001',
    '550e8400-e29b-41d4-a716-446655440001',
    'DATABASE_INITIALIZATION',
    'SYSTEM',
    'system',
    '{"action": "Database initialization completed", "user": "dhamodaran@outlook.in", "blog": "java-21-loom"}',
    '127.0.0.1',
    'Database Initialization Service',
    CURRENT_TIMESTAMP
);
