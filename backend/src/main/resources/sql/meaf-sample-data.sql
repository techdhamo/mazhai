-- MEAF Sample Data for Tools Domain and Hash Generator Product
-- Creates the complete 8-layer hierarchy with entitlements

-- Level 1: Domain - Tools
INSERT INTO domain_master (domain_id, slug, name, description) VALUES
('550e8400-e29b-41d4-a716-446655440100', 'tools', 'Tools', 'Developer tools and utilities')
ON CONFLICT (domain_id) DO NOTHING;

-- Level 2: Product - Hash Generator
INSERT INTO product_master (product_id, domain_id, slug, name, description) VALUES
('550e8400-e29b-41d4-a716-446655440200', '550e8400-e29b-41d4-a716-446655440100', 'hash-generator', 'Hash Generator', 'Generate various hash types for data integrity')
ON CONFLICT (product_id) DO NOTHING;

-- Level 3: Sub-Products - Different hash algorithms
INSERT INTO subproduct_master (subproduct_id, product_id, slug, name, description) VALUES
('550e8400-e29b-41d4-a716-446655440300', '550e8400-e29b-41d4-a716-446655440200', 'sha256', 'SHA256', 'SHA-256 hash algorithm'),
('550e8400-e29b-41d4-a716-446655440310', '550e8400-e29b-41d4-a716-446655440200', 'bcrypt', 'Bcrypt', 'Bcrypt password hashing'),
('550e8400-e29b-41d4-a716-446655440320', '550e8400-e29b-41d4-a716-446655440200', 'md5', 'MD5', 'MD5 hash algorithm'),
('550e8400-e29b-41d4-a716-446655440330', '550e8400-e29b-41d4-a716-446655440200', 'sha1', 'SHA1', 'SHA-1 hash algorithm')
ON CONFLICT (subproduct_id) DO NOTHING;

-- Level 4: Screens - Main workspace for each subproduct
INSERT INTO screen_master (screen_id, subproduct_id, slug, name, description) VALUES
('550e8400-e29b-41d4-a716-446655440400', '550e8400-e29b-41d4-a716-446655440300', 'main-workspace', 'Main Workspace', 'Primary workspace for SHA256 hashing'),
('550e8400-e29b-41d4-a716-446655440410', '550e8400-e29b-41d4-a716-446655440310', 'main-workspace', 'Main Workspace', 'Primary workspace for Bcrypt hashing'),
('550e8400-e29b-41d4-a716-446655440420', '550e8400-e29b-41d4-a716-446655440320', 'main-workspace', 'Main Workspace', 'Primary workspace for MD5 hashing'),
('550e8400-e29b-41d4-a716-446655440430', '550e8400-e29b-41d4-a716-446655440330', 'main-workspace', 'Main Workspace', 'Primary workspace for SHA1 hashing')
ON CONFLICT (screen_id) DO NOTHING;

-- Level 5: Layouts - Different UI layouts
INSERT INTO layout_master (layout_id, screen_id, slug, name, description) VALUES
-- SHA256 layouts
('550e8400-e29b-41d4-a716-446655440500', '550e8400-e29b-41d4-a716-446655440400', 'basic-panel', 'Basic Panel', 'Simple hash input and output panel'),
('550e8400-e29b-41d4-a716-446655440510', '550e8400-e29b-41d4-a716-446655440400', 'advanced-settings', 'Advanced Settings', 'Advanced configuration options'),
('550e8400-e29b-41d4-a716-446655440520', '550e8400-e29b-41d4-a716-446655440400', 'file-upload', 'File Upload', 'File upload and batch processing'),
-- Bcrypt layouts
('550e8400-e29b-41d4-a716-446655440530', '550e8400-e29b-41d4-a716-446655440410', 'basic-panel', 'Basic Panel', 'Simple password hashing panel'),
('550e8400-e29b-41d4-a716-446655440540', '550e8400-e29b-41d4-a716-446655440410', 'advanced-settings', 'Advanced Settings', 'Bcrypt configuration options')
ON CONFLICT (layout_id) DO NOTHING;

-- Level 6: Features - Core functionality
INSERT INTO feature_master (feature_id, layout_id, slug, name, description) VALUES
-- SHA256 features
('550e8400-e29b-41d4-a716-446655440600', '550e8400-e29b-41d4-a716-446655440500', 'text-hashing', 'Text Hashing', 'Hash text strings'),
('550e8400-e29b-41d4-a716-446655440610', '550e8400-e29b-41d4-a716-446655440500', 'file-hashing', 'File Hashing', 'Hash file contents'),
('550e8400-e29b-41d4-a716-446655440620', '550e8400-e29b-41d4-a716-446655440520', 'batch-processing', 'Batch Processing', 'Process multiple files'),
('550e8400-e29b-41d4-a716-446655440630', '550e8400-e29b-41d4-a716-446655440510', 'hash-comparison', 'Hash Comparison', 'Compare multiple hashes'),
-- Bcrypt features
('550e8400-e29b-41d4-a716-446655440640', '550e8400-e29b-41d4-a716-446655440530', 'password-hashing', 'Password Hashing', 'Hash passwords with Bcrypt'),
('550e8400-e29b-41d4-a716-446655440650', '550e8400-e29b-41d4-a716-446655440540', 'strength-testing', 'Strength Testing', 'Test password strength')
ON CONFLICT (feature_id) DO NOTHING;

-- Level 7: Functions - Specific operations
INSERT INTO function_master (function_id, feature_id, slug, name, description) VALUES
-- SHA256 functions
('550e8400-e29b-41d4-a716-446655440700', '550e8400-e29b-41d4-a716-446655440600', 'sha256_text_hash', 'SHA256 Text Hash', 'Generate SHA256 hash from text'),
('550e8400-e29b-41d4-a716-446655440710', '550e8400-e29b-41d4-a716-446655440600', 'copy_hash_output', 'Copy Hash Output', 'Copy generated hash to clipboard'),
('550e8400-e29b-41d4-a716-446655440720', '550e8400-e29b-41d4-a716-446655440610', 'sha256_file_hash', 'SHA256 File Hash', 'Generate SHA256 hash from file'),
('550e8400-e29b-41d4-a716-446655440730', '550e8400-e29b-41d4-a716-446655440620', 'batch_file_hash', 'Batch File Hash', 'Process multiple files'),
('550e8400-e29b-41d4-a716-446655440740', '550e8400-e29b-41d4-a716-446655440630', 'compare_hashes', 'Compare Hashes', 'Compare hash values'),
-- Bcrypt functions
('550e8400-e29b-41d4-a716-446655440750', '550e8400-e29b-41d4-a716-446655440640', 'bcrypt_hash', 'Bcrypt Hash', 'Generate Bcrypt hash'),
('550e8400-e29b-41d4-a716-446655440760', '550e8400-e29b-41d4-a716-446655440640', 'bcrypt_verify', 'Bcrypt Verify', 'Verify Bcrypt hash'),
('550e8400-e29b-41d4-a716-446655440650', '550e8400-e29b-41d4-a716-446655440650', 'password_strength_check', 'Password Strength Check', 'Check password strength')
ON CONFLICT (function_id) DO NOTHING;

-- Level 8: Attributes - Configuration parameters
INSERT INTO attribute_master (attribute_id, function_id, slug, name, description, data_type, default_value) VALUES
-- SHA256 text hash attributes
('550e8400-e29b-41d4-a716-446655440800', '550e8400-e29b-41d4-a716-446655440700', 'max_input_length', 'Max Input Length', 'Maximum text input length', 'INTEGER', '1000000'),
('550e8400-e29b-41d4-a716-446655440810', '550e8400-e29b-41d4-a716-446655440700', 'output_format', 'Output Format', 'Hash output format', 'STRING', '"hex"'),
-- SHA256 file hash attributes
('550e8400-e29b-41d4-a716-446655440820', '550e8400-e29b-41d4-a716-446655440720', 'max_file_size_mb', 'Max File Size (MB)', 'Maximum file size in MB', 'INTEGER', '100'),
('550e8400-e29b-41d4-a716-446655440830', '550e8400-e29b-41d4-a716-446655440720', 'allowed_file_types', 'Allowed File Types', 'Allowed file extensions', 'JSON', '["txt", "pdf", "doc", "docx", "jpg", "png"]'),
-- Batch processing attributes
('550e8400-e29b-41d4-a716-446655440840', '550e8400-e29b-41d4-a716-446655440730', 'max_batch_size', 'Max Batch Size', 'Maximum files per batch', 'INTEGER', '10'),
('550e8400-e29b-41d4-a716-446655440850', '550e8400-e29b-41d4-a716-446655440730', 'parallel_processing', 'Parallel Processing', 'Enable parallel processing', 'BOOLEAN', 'true'),
-- Bcrypt attributes
('550e8400-e29b-41d4-a716-446655440860', '550e8400-e29b-41d4-a716-446655440750', 'bcrypt_rounds', 'Bcrypt Rounds', 'Bcrypt strength factor', 'INTEGER', '10'),
('550e8400-e29b-41d4-a716-446655440870', '550e8400-e29b-41d4-a716-446655440750', 'include_salt', 'Include Salt', 'Include salt in output', 'BOOLEAN', 'true')
ON CONFLICT (attribute_id) DO NOTHING;

-- Tier Entitlement Configurations
-- GUEST tier - Limited access
INSERT INTO tier_entitlement_config (tier_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value) VALUES
(1, 'DOMAIN', '550e8400-e29b-41d4-a716-446655440100', TRUE, NULL), -- Tools domain
(1, 'PRODUCT', '550e8400-e29b-41d4-a716-446655440200', TRUE, NULL), -- Hash Generator
(1, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440300', TRUE, NULL), -- SHA256
(1, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440700', TRUE, NULL), -- SHA256 text hash
(1, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440710', TRUE, NULL), -- Copy hash output
(1, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440800', TRUE, '"1000"'), -- Max input length: 1000 chars
(1, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440820', TRUE, '"1"') -- Max file size: 1MB
ON CONFLICT (tier_id, entitlement_type, entitlement_ref_id) DO NOTHING;

-- FREE tier - Standard access
INSERT INTO tier_entitlement_config (tier_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value) VALUES
(2, 'DOMAIN', '550e8400-e29b-41d4-a716-446655440100', TRUE, NULL), -- Tools domain
(2, 'PRODUCT', '550e8400-e29b-41d4-a716-446655440200', TRUE, NULL), -- Hash Generator
(2, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440300', TRUE, NULL), -- SHA256
(2, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440310', TRUE, NULL), -- Bcrypt
(2, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440700', TRUE, NULL), -- SHA256 text hash
(2, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440710', TRUE, NULL), -- Copy hash output
(2, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440720', TRUE, NULL), -- SHA256 file hash
(2, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440750', TRUE, NULL), -- Bcrypt hash
(2, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440760', TRUE, NULL), -- Bcrypt verify
(2, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440800', TRUE, '"100000"'), -- Max input length: 100K chars
(2, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440820', TRUE, '"10"'), -- Max file size: 10MB
(2, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440860', TRUE, '"12"') -- Bcrypt rounds: 12
ON CONFLICT (tier_id, entitlement_type, entitlement_ref_id) DO NOTHING;

-- PRO tier - Full access
INSERT INTO tier_entitlement_config (tier_id, entitlement_type, entitlement_ref_id, is_enabled, attribute_value) VALUES
(3, 'DOMAIN', '550e8400-e29b-41d4-a716-446655440100', TRUE, NULL), -- Tools domain
(3, 'PRODUCT', '550e8400-e29b-41d4-a716-446655440200', TRUE, NULL), -- Hash Generator
(3, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440300', TRUE, NULL), -- SHA256
(3, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440310', TRUE, NULL), -- Bcrypt
(3, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440320', TRUE, NULL), -- MD5
(3, 'SUBPRODUCT', '550e8400-e29b-41d4-a716-446655440330', TRUE, NULL), -- SHA1
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440700', TRUE, NULL), -- All SHA256 functions
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440710', TRUE, NULL),
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440720', TRUE, NULL),
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440730', TRUE, NULL), -- Batch processing
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440740', TRUE, NULL), -- Hash comparison
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440750', TRUE, NULL), -- All Bcrypt functions
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440760', TRUE, NULL),
(3, 'FUNCTION', '550e8400-e29b-41d4-a716-446655440650', TRUE, NULL), -- Password strength
(3, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440800', TRUE, '"10000000"'), -- Max input length: 10M chars
(3, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440820', TRUE, '"500"'), -- Max file size: 500MB
(3, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440840', TRUE, '"100"'), -- Max batch size: 100 files
(3, 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440860', TRUE, '"16"') -- Bcrypt rounds: 16
ON CONFLICT (tier_id, entitlement_type, entitlement_ref_id) DO NOTHING;

-- Feature Flags
INSERT INTO feature_flag (flag_id, slug, name, description, is_enabled, rollout_percentage, target_tiers) VALUES
('550e8400-e29b-41d4-a716-446655440900', 'batch-processing', 'Batch Processing', 'Enable batch file processing', TRUE, 100, ARRAY[2, 3]),
('550e8400-e29b-41d4-a716-446655440910', 'hash-comparison', 'Hash Comparison', 'Enable hash comparison tool', TRUE, 100, ARRAY[2, 3]),
('550e8400-e29b-41d4-a716-446655440920', 'advanced-bcrypt', 'Advanced Bcrypt', 'Enable advanced Bcrypt features', FALSE, 50, ARRAY[3])
ON CONFLICT (flag_id) DO NOTHING;

-- Verify the hierarchy
SELECT 'MEAF Hierarchy Verification' as status,
       COUNT(DISTINCT dm.domain_id) as domains,
       COUNT(DISTINCT pm.product_id) as products,
       COUNT(DISTINCT spm.subproduct_id) as subproducts,
       COUNT(DISTINCT sm.screen_id) as screens,
       COUNT(DISTINCT lm.layout_id) as layouts,
       COUNT(DISTINCT fm.feature_id) as features,
       COUNT(DISTINCT fum.function_id) as functions,
       COUNT(DISTINCT am.attribute_id) as attributes
FROM domain_master dm
LEFT JOIN product_master pm ON dm.domain_id = pm.domain_id
LEFT JOIN subproduct_master spm ON pm.product_id = spm.product_id
LEFT JOIN screen_master sm ON spm.subproduct_id = sm.screen_id
LEFT JOIN layout_master lm ON sm.screen_id = lm.screen_id
LEFT JOIN feature_master fm ON lm.layout_id = fm.feature_id
LEFT JOIN function_master fum ON fm.feature_id = fum.function_id
LEFT JOIN attribute_master am ON fum.function_id = am.function_id
WHERE dm.slug = 'tools';
