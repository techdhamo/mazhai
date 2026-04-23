-- ============================================================================
-- MEAF Seed Data: Initial hierarchy and tier policies for Mazhai
-- 8-Level Normalized Schema
-- ============================================================================

-- ============================================================================
-- TIER MASTER DATA
-- ============================================================================

INSERT INTO TIER_MASTER (tier_id, tier_name, display_name, description) VALUES
(1, 'GUEST', 'Guest User', 'Unauthenticated users with limited access'),
(2, 'FREE', 'Free Tier', 'Registered users with standard features'),
(3, 'PRO', 'Pro Tier', 'Premium users with full access and higher limits');

-- ============================================================================
-- LEVEL 1: DOMAIN
-- ============================================================================

INSERT INTO DOMAIN_MASTER (domain_id, slug, name, description) VALUES
('d1000000-0000-0000-0000-000000000001', 'tools', 'Developer Tools', 'Collection of developer productivity tools'),
('d1000000-0000-0000-0000-000000000002', 'learn', 'Learning Hub', 'Tutorials and educational content'),
('d1000000-0000-0000-0000-000000000003', 'blog', 'Blog', 'Technical articles and insights');

-- ============================================================================
-- LEVEL 2: PRODUCT (Hash Generator)
-- ============================================================================

INSERT INTO PRODUCT_MASTER (product_id, domain_id, slug, name, description) VALUES
('p1000000-0000-0000-0000-000000000001', 'd1000000-0000-0000-0000-000000000001', 'hash-generator', 'Hash Generator', 'Cryptographic hash generation tool'),
('p1000000-0000-0000-0000-000000000002', 'd1000000-0000-0000-0000-000000000001', 'pii-redactor', 'PII Redactor', 'DPDP Act compliant log sanitizer'),
('p1000000-0000-0000-0000-000000000003', 'd1000000-0000-0000-0000-000000000001', 'jvm-analyzer', 'JVM Thread Dump Analyzer', 'Java 21 Virtual Threads analyzer');

-- ============================================================================
-- LEVEL 3: SUB-PRODUCT (Hash Algorithms)
-- ============================================================================

INSERT INTO SUBPRODUCT_MASTER (subproduct_id, product_id, slug, name, description) VALUES
-- Hash Generator Sub-Products
('s1000000-0000-0000-0000-000000000001', 'p1000000-0000-0000-0000-000000000001', 'sha256', 'SHA-256', 'SHA-256 cryptographic hash algorithm'),
('s1000000-0000-0000-0000-000000000002', 'p1000000-0000-0000-0000-000000000001', 'sha512', 'SHA-512', 'SHA-512 cryptographic hash algorithm'),
('s1000000-0000-0000-0000-000000000003', 'p1000000-0000-0000-0000-000000000001', 'sha1', 'SHA-1', 'SHA-1 hash algorithm (legacy)'),
('s1000000-0000-0000-0000-000000000004', 'p1000000-0000-0000-0000-000000000001', 'sha3', 'SHA-3', 'SHA-3 cryptographic hash algorithm'),
('s1000000-0000-0000-0000-000000000005', 'p1000000-0000-0000-0000-000000000001', 'md5', 'MD5', 'MD5 hash algorithm (legacy)'),
('s1000000-0000-0000-0000-000000000006', 'p1000000-0000-0000-0000-000000000001', 'bcrypt', 'Bcrypt', 'Bcrypt password hashing'),
('s1000000-0000-0000-0000-000000000007', 'p1000000-0000-0000-0000-000000000001', 'argon2', 'Argon2', 'Argon2 password hashing');

-- ============================================================================
-- LEVEL 4: SCREEN
-- ============================================================================

INSERT INTO SCREEN_MASTER (screen_id, subproduct_id, slug, name, description) VALUES
-- SHA-256 Screens
('sc100000-0000-0000-0000-000000000001', 's1000000-0000-0000-0000-000000000001', 'main-workspace', 'Main Workspace', 'Primary hash generation interface'),
('sc100000-0000-0000-0000-000000000002', 's1000000-0000-0000-0000-000000000002', 'main-workspace', 'Main Workspace', 'Primary hash generation interface'),
('sc100000-0000-0000-0000-000000000003', 's1000000-0000-0000-0000-000000000006', 'main-workspace', 'Main Workspace', 'Bcrypt password hashing interface');

-- ============================================================================
-- LEVEL 5: LAYOUT
-- ============================================================================

INSERT INTO LAYOUT_MASTER (layout_id, screen_id, slug, name, description) VALUES
-- Main Workspace Layouts
('l1100000-0000-0000-0000-000000000001', 'sc100000-0000-0000-0000-000000000001', 'input-panel', 'Input Panel', 'Text and file input area'),
('l1100000-0000-0000-0000-000000000002', 'sc100000-0000-0000-0000-000000000001', 'output-panel', 'Output Panel', 'Hash result display area'),
('l1100000-0000-0000-0000-000000000003', 'sc100000-0000-0000-0000-000000000001', 'advanced-settings-panel', 'Advanced Settings', 'HMAC and advanced options'),
('l1100000-0000-0000-0000-000000000004', 'sc100000-0000-0000-0000-000000000003', 'input-panel', 'Input Panel', 'Password input area'),
('l1100000-0000-0000-0000-000000000005', 'sc100000-0000-0000-0000-000000000003', 'settings-panel', 'Settings Panel', 'Cost factor configuration');

-- ============================================================================
-- LEVEL 6: FEATURE
-- ============================================================================

INSERT INTO FEATURE_MASTER (feature_id, layout_id, slug, name, description) VALUES
-- Input Panel Features
('f1110000-0000-0000-0000-000000000001', 'l1100000-0000-0000-0000-000000000001', 'file-hashing', 'File Hashing', 'Upload and hash files'),
('f1110000-0000-0000-0000-000000000002', 'l1100000-0000-0000-0000-000000000001', 'text-hashing', 'Text Hashing', 'Hash text input'),
('f1110000-0000-0000-0000-000000000003', 'l1100000-0000-0000-0000-000000000002', 'copy-output', 'Copy Output', 'Copy hash result to clipboard'),
('f1110000-0000-0000-0000-000000000004', 'l1100000-0000-0000-0000-000000000003', 'hmac-generation', 'HMAC Generation', 'Generate keyed-hash authentication codes'),
('f1110000-0000-0000-0000-000000000005', 'l1100000-0000-0000-0000-000000000004', 'password-hashing', 'Password Hashing', 'Hash passwords with Bcrypt'),
('f1110000-0000-0000-0000-000000000006', 'l1100000-0000-0000-0000-000000000005', 'cost-factor-config', 'Cost Factor Configuration', 'Configure Bcrypt cost factor');

-- ============================================================================
-- LEVEL 7: FUNCTION
-- ============================================================================

INSERT INTO FUNCTION_MASTER (function_id, feature_id, slug, name, description) VALUES
-- File Hashing Functions
('fn111000-0000-0000-0000-000000000001', 'f1110000-0000-0000-0000-000000000001', 'sha256_file_hash_execute', 'Execute SHA-256 File Hash', 'Process file and generate SHA-256 hash'),
('fn111000-0000-0000-0000-000000000002', 'f1110000-0000-0000-0000-000000000001', 'validate_file_size', 'Validate File Size', 'Check if file size is within limits'),
('fn111000-0000-0000-0000-000000000003', 'f1110000-0000-0000-0000-000000000002', 'sha256_text_hash_execute', 'Execute SHA-256 Text Hash', 'Process text and generate SHA-256 hash'),
('fn111000-0000-0000-0000-000000000004', 'f1110000-0000-0000-0000-000000000003', 'copy_to_clipboard', 'Copy to Clipboard', 'Copy hash result to clipboard'),
('fn111000-0000-0000-0000-000000000005', 'f1110000-0000-0000-0000-000000000004', 'generate_hmac', 'Generate HMAC', 'Generate HMAC with secret key'),
('fn111000-0000-0000-0000-000000000006', 'f1110000-0000-0000-0000-000000000005', 'bcrypt_hash_execute', 'Execute Bcrypt Hash', 'Hash password with Bcrypt'),
('fn111000-0000-0000-0000-000000000007', 'f1110000-0000-0000-0000-000000000006', 'set_cost_factor', 'Set Cost Factor', 'Configure Bcrypt cost factor');

-- ============================================================================
-- LEVEL 8: ATTRIBUTE
-- ============================================================================

INSERT INTO ATTRIBUTE_MASTER (attribute_id, function_id, slug, name, description, default_value) VALUES
-- File Hash Attributes
('a1111000-0000-0000-0000-000000000001', 'fn111000-0000-0000-0000-000000000001', 'max_file_upload_bytes', 'Maximum File Upload Size', 'Maximum file size in bytes', '{"value": 838860800, "unit": "bytes", "display": "800MB"}'),
('a1111000-0000-0000-0000-000000000002', 'fn111000-0000-0000-0000-000000000001', 'allowed_file_types', 'Allowed File Types', 'Permitted file extensions', '{"value": ["*"], "description": "All file types allowed"}'),
('a1111000-0000-0000-0000-000000000003', 'fn111000-0000-0000-0000-000000000001', 'chunk_size_bytes', 'Chunk Size', 'File processing chunk size', '{"value": 67108864, "unit": "bytes", "display": "64MB"}'),

-- Bcrypt Attributes
('a1111000-0000-0000-0000-000000000004', 'fn111000-0000-0000-0000-000000000006', 'max_cost_factor', 'Maximum Cost Factor', 'Maximum Bcrypt cost factor', '{"value": 12, "min": 4, "max": 15}'),
('a1111000-0000-0000-0000-000000000005', 'fn111000-0000-0000-0000-000000000006', 'default_cost_factor', 'Default Cost Factor', 'Default Bcrypt cost factor', '{"value": 10}'),

-- HMAC Attributes
('a1111000-0000-0000-0000-000000000006', 'fn111000-0000-0000-0000-000000000005', 'max_key_length', 'Maximum Key Length', 'Maximum HMAC key length', '{"value": 1024, "unit": "characters"}');

-- ============================================================================
-- TIER ENTITLEMENT CONFIG (The Policy Engine)
-- ============================================================================

-- GUEST TIER: Limited access, 800MB file limit
INSERT INTO TIER_ENTITLEMENT_CONFIG (tier_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value, priority) VALUES
-- Product Access
(1, 'PRODUCT', 'p1000000-0000-0000-0000-000000000001', TRUE, NULL, 10), -- Hash Generator: ALLOW
(1, 'PRODUCT', 'p1000000-0000-0000-0000-000000000002', FALSE, NULL, 10), -- PII Redactor: DENY
(1, 'PRODUCT', 'p1000000-0000-0000-0000-000000000003', FALSE, NULL, 10), -- JVM Analyzer: DENY

-- File Size Limit (800MB)
(1, 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000001', TRUE, '{"value": 838860800, "unit": "bytes", "display": "800MB"}', 10),

-- Bcrypt Cost Factor (max 10)
(1, 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000004', TRUE, '{"value": 10, "min": 4, "max": 10}', 10);

-- FREE TIER: Standard access, 800MB file limit
INSERT INTO TIER_ENTITLEMENT_CONFIG (tier_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value, priority) VALUES
-- Product Access
(2, 'PRODUCT', 'p1000000-0000-0000-0000-000000000001', TRUE, NULL, 20), -- Hash Generator: ALLOW
(2, 'PRODUCT', 'p1000000-0000-0000-0000-000000000002', TRUE, NULL, 20), -- PII Redactor: ALLOW
(2, 'PRODUCT', 'p1000000-0000-0000-0000-000000000003', TRUE, NULL, 20), -- JVM Analyzer: ALLOW

-- File Size Limit (800MB)
(2, 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000001', TRUE, '{"value": 838860800, "unit": "bytes", "display": "800MB"}', 20),

-- Bcrypt Cost Factor (max 12)
(2, 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000004', TRUE, '{"value": 12, "min": 4, "max": 12}', 20);

-- PRO TIER: Full access, 10GB file limit
INSERT INTO TIER_ENTITLEMENT_CONFIG (tier_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value, priority) VALUES
-- Product Access
(3, 'PRODUCT', 'p1000000-0000-0000-0000-000000000001', TRUE, NULL, 30), -- Hash Generator: ALLOW
(3, 'PRODUCT', 'p1000000-0000-0000-0000-000000000002', TRUE, NULL, 30), -- PII Redactor: ALLOW
(3, 'PRODUCT', 'p1000000-0000-0000-0000-000000000003', TRUE, NULL, 30), -- JVM Analyzer: ALLOW

-- File Size Limit (10GB)
(3, 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000001', TRUE, '{"value": 10737418240, "unit": "bytes", "display": "10GB"}', 30),

-- Bcrypt Cost Factor (max 15)
(3, 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000004', TRUE, '{"value": 15, "min": 4, "max": 15}', 30);

-- ============================================================================
-- EXAMPLE: User Override (Referral Reward)
-- ============================================================================

-- Example: Give a specific user PRO-level file size for 30 days
-- INSERT INTO USER_ENTITLEMENT_OVERRIDE (user_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value, reason, expires_at) VALUES
-- ('user-uuid-here', 'ATTRIBUTE', 'a1111000-0000-0000-0000-000000000001', TRUE, '{"value": 10737418240, "unit": "bytes", "display": "10GB"}', 'Referral Reward', CURRENT_TIMESTAMP + INTERVAL '30 days');
