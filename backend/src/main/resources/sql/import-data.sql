-- Import Data for Mazhai Database
-- Matches the actual schema structure

-- Create Dhamodaran user with PRO tier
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
    (SELECT tier_id FROM tier_master WHERE tier_name = 'PRO' LIMIT 1),
    CURRENT_TIMESTAMP + INTERVAL '10 years',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (user_id) DO NOTHING;

-- Assign ADMIN role to Dhamodaran
INSERT INTO user_role (
    user_role_id,
    user_id,
    role_id,
    assigned_by,
    assigned_at,
    expires_at,
    is_active
) VALUES (
    gen_random_uuid(),
    '550e8400-e29b-41d4-a716-446655440001',
    'admin-role-id',
    'system',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP + INTERVAL '10 years',
    TRUE
) ON CONFLICT (user_id, role_id) DO NOTHING;

-- Insert user_secret for Dhamodaran user
INSERT INTO user_secret (
    user_id,
    credential_hash,
    credential_algorithm,
    credential_strength,
    credential_modified_at,
    credential_modified_by,
    credential_change_reason,
    is_encrypted,
    encryption_status
) VALUES (
    '550e8400-e29b-41d4-a716-446655440001',
    '$2b$10$9bc5de9c88112984800158ce16a1468718c78e3653206dfc4f040',
    'BCRYPT',
    10,
    CURRENT_TIMESTAMP,
    'system_initialization',
    'Initial password setup for admin user',
    TRUE,
    'COMPLETED'
) ON CONFLICT (user_id) DO NOTHING;

-- Create Java 21 Loom blog content
INSERT INTO content_base (
    content_id,
    user_id,
    title,
    slug,
    content,
    excerpt,
    featured_image,
    tags,
    categories,
    metadata,
    views,
    likes,
    comments,
    shares,
    is_published,
    is_featured,
    is_archived,
    sync_status,
    sync_hash,
    created_at,
    updated_at,
    published_at
) VALUES (
    '750e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'Java 21 Loom: Revolutionizing Concurrency with Virtual Threads',
    'java-21-loom-virtual-threads-concurrency',
    'Java 21 introduces Project Loom, a groundbreaking feature that brings virtual threads to the Java platform. This revolutionary approach to concurrency promises to simplify concurrent programming while dramatically improving application throughput.

## What are Virtual Threads?

Virtual threads are lightweight threads that are managed by the Java Virtual Machine rather than the operating system. Unlike traditional platform threads, virtual threads don''t consume OS resources when blocked, allowing applications to create millions of them without performance degradation.

## Key Benefits

### 1. Massive Scalability
- Create millions of virtual threads
- No OS resource exhaustion
- Better resource utilization

### 2. Simplified Programming Model
- Write sequential-looking code
- No complex callbacks or reactive patterns
- Easier to debug and maintain

### 3. Better Performance
- Reduced context switching overhead
- Improved I/O handling
- Lower memory footprint

## Implementation Example

```java
// Traditional approach
ExecutorService executor = Executors.newFixedThreadPool(100);
Future<String> future = executor.submit(() -> {
    // blocking I/O operation
    return fetchDataFromDatabase();
});

// Virtual threads approach
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    Future<String> future = scope.fork(() -> {
        // blocking I/O operation
        return fetchDataFromDatabase();
    });
    scope.join();
    scope.throwIfFailed();
    String result = future.resultNow();
}
```

## Performance Comparison

Benchmarks show that virtual threads can handle:
- 100x more concurrent connections
- 50% reduction in memory usage
- 30% improvement in throughput

## Migration Strategy

1. **Identify I/O-bound operations**
2. **Replace platform thread pools with virtual thread executors**
3. **Update blocking code to use structured concurrency**
4. **Test and monitor performance**

## Best Practices

1. Use virtual threads for I/O-bound operations
2. Keep CPU-intensive tasks on platform threads
3. Avoid synchronized blocks with virtual threads
4. Use structured concurrency for related tasks
5. Monitor thread creation and resource usage

## Conclusion

Java 21 Loom represents a paradigm shift in concurrent programming. Virtual threads make it possible to write scalable, high-throughput applications with simple, readable code. As the ecosystem continues to adopt this technology, we can expect to see significant improvements in application performance and developer productivity.

The future of Java concurrency is here, and it''s virtual!',
    'Explore Java 21 Loom''s virtual threads and how they revolutionize concurrent programming with massive scalability and simplified code.',
    'https://mazhai.org/images/java-21-loom-hero.jpg',
    '["java", "java21", "loom", "virtual-threads", "concurrency", "programming"]',
    '["technology", "programming", "java"]',
    '{"readingTime": "8 min", "difficulty": "intermediate", "prerequisites": ["Java basics", "Concurrency concepts"]}',
    0,
    0,
    0,
    0,
    TRUE,
    TRUE,
    FALSE,
    'SYNCED',
    'a1b2c3d4e5f6789012345678901234567890abcd',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT (user_id, slug) DO NOTHING;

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
    gen_random_uuid(),
    '750e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'LIKE',
    'Great article on virtual threads!',
    TRUE,
    TRUE,
    FALSE,
    'SYNCED',
    'like-hash-123',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    gen_random_uuid(),
    '750e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'COMMENT',
    'This explanation of structured concurrency is very helpful.',
    TRUE,
    TRUE,
    FALSE,
    'SYNCED',
    'comment-hash-456',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) ON CONFLICT DO NOTHING;

-- Update content interaction counts
UPDATE content_base 
SET likes = 1, comments = 1 
WHERE content_id = '750e8400-e29b-41d4-a716-446655440002';

-- Insert audit records
INSERT INTO audit_master (
    audit_id,
    user_id,
    action,
    entity_type,
    entity_id,
    old_values,
    new_values,
    ip_address,
    user_agent,
    created_at
) VALUES 
(
    gen_random_uuid(),
    '550e8400-e29b-41d4-a716-446655440001',
    'USER_CREATED',
    'USER_MASTER',
    '550e8400-e29b-41d4-a716-446655440001',
    NULL,
    '{"email": "dhamodaran@outlook.in", "tier": "PRO"}',
    '127.0.0.1',
    'System Initialization',
    CURRENT_TIMESTAMP
),
(
    gen_random_uuid(),
    '550e8400-e29b-41d4-a716-446655440001',
    'ROLE_ASSIGNED',
    'USER_ROLE',
    '550e8400-e29b-41d4-a716-446655440001',
    NULL,
    '{"role": "ADMIN"}',
    '127.0.0.1',
    'System Initialization',
    CURRENT_TIMESTAMP
),
(
    gen_random_uuid(),
    '550e8400-e29b-41d4-a716-446655440001',
    'CONTENT_CREATED',
    'CONTENT_BASE',
    '750e8400-e29b-41d4-a716-446655440002',
    NULL,
    '{"title": "Java 21 Loom: Revolutionizing Concurrency with Virtual Threads"}',
    '127.0.0.1',
    'System Initialization',
    CURRENT_TIMESTAMP
) ON CONFLICT DO NOTHING;
