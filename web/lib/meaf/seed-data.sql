-- MEAF Seed Data: Initial catalog and tier policies for Mazhai

-- ============================================================================
-- DOMAIN: tools
-- ============================================================================

INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('domain_tools', 'tools', 'domain', NULL, 'Tools', 'Developer tools domain', 'ALLOW', '{}');

-- ============================================================================
-- PRODUCT: hash-generator
-- ============================================================================

INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('product_hash_generator', 'tools.hash-generator', 'product', 'tools', 'Hash Generator', 'Cryptographic hash generation tool', 'ALLOW', '{}');

-- Sub-Products: Hash Algorithms
INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('subproduct_sha256', 'tools.hash-generator.sha256', 'sub-product', 'tools.hash-generator', 'SHA-256', 'SHA-256 hash algorithm', 'ALLOW', '{}'),
('subproduct_sha512', 'tools.hash-generator.sha512', 'sub-product', 'tools.hash-generator', 'SHA-512', 'SHA-512 hash algorithm', 'ALLOW', '{}'),
('subproduct_sha1', 'tools.hash-generator.sha1', 'sub-product', 'tools.hash-generator', 'SHA-1', 'SHA-1 hash algorithm (legacy)', 'ALLOW', '{}'),
('subproduct_sha3', 'tools.hash-generator.sha3', 'sub-product', 'tools.hash-generator', 'SHA-3', 'SHA-3 hash algorithm', 'ALLOW', '{}'),
('subproduct_md5', 'tools.hash-generator.md5', 'sub-product', 'tools.hash-generator', 'MD5', 'MD5 hash algorithm (legacy)', 'ALLOW', '{}'),
('subproduct_bcrypt', 'tools.hash-generator.bcrypt', 'sub-product', 'tools.hash-generator', 'Bcrypt', 'Bcrypt password hashing', 'ALLOW', '{}'),
('subproduct_argon2', 'tools.hash-generator.argon2', 'sub-product', 'tools.hash-generator', 'Argon2', 'Argon2 password hashing', 'ALLOW', '{}');

-- Features: File Hashing
INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('feature_sha256_file', 'tools.hash-generator.sha256.file-hashing', 'feature', 'tools.hash-generator.sha256', 'SHA-256 File Hashing', 'Hash files with SHA-256', 'ALLOW', '{"max_file_upload_bytes": 838860800}'),
('feature_sha512_file', 'tools.hash-generator.sha512.file-hashing', 'feature', 'tools.hash-generator.sha512', 'SHA-512 File Hashing', 'Hash files with SHA-512', 'ALLOW', '{"max_file_upload_bytes": 838860800}'),
('feature_md5_file', 'tools.hash-generator.md5.file-hashing', 'feature', 'tools.hash-generator.md5', 'MD5 File Hashing', 'Hash files with MD5', 'ALLOW', '{"max_file_upload_bytes": 838860800}'),
('feature_sha3_file', 'tools.hash-generator.sha3.file-hashing', 'feature', 'tools.hash-generator.sha3', 'SHA-3 File Hashing', 'Hash files with SHA-3', 'ALLOW', '{"max_file_upload_bytes": 838860800}');

-- Features: Password Hashing
INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('feature_bcrypt_password', 'tools.hash-generator.bcrypt.password-hashing', 'feature', 'tools.hash-generator.bcrypt', 'Bcrypt Password Hashing', 'Hash passwords with Bcrypt', 'ALLOW', '{"max_cost_factor": 12}'),
('feature_argon2_password', 'tools.hash-generator.argon2.password-hashing', 'feature', 'tools.hash-generator.argon2', 'Argon2 Password Hashing', 'Hash passwords with Argon2', 'ALLOW', '{"max_memory_kb": 65536}');

-- Functions: Execute
INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('function_sha256_execute', 'tools.hash-generator.sha256.file-hashing.execute', 'function', 'tools.hash-generator.sha256.file-hashing', 'Execute SHA-256 Hash', 'Execute SHA-256 file hashing', 'ALLOW', '{}'),
('function_sha512_execute', 'tools.hash-generator.sha512.file-hashing.execute', 'function', 'tools.hash-generator.sha512.file-hashing', 'Execute SHA-512 Hash', 'Execute SHA-512 file hashing', 'ALLOW', '{}'),
('function_bcrypt_execute', 'tools.hash-generator.bcrypt.password-hashing.execute', 'function', 'tools.hash-generator.bcrypt.password-hashing', 'Execute Bcrypt Hash', 'Execute Bcrypt password hashing', 'ALLOW', '{}');

-- Attributes
INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('attr_sha256_max_bytes', 'tools.hash-generator.sha256.file-hashing.max_file_upload_bytes', 'attribute', 'tools.hash-generator.sha256.file-hashing', 'Max File Size', 'Maximum file upload size in bytes', 'ALLOW', '{"value": 838860800}'),
('attr_bcrypt_max_cost', 'tools.hash-generator.bcrypt.password-hashing.max_cost_factor', 'attribute', 'tools.hash-generator.bcrypt.password-hashing', 'Max Cost Factor', 'Maximum Bcrypt cost factor', 'ALLOW', '{"value": 12}');

-- ============================================================================
-- PRODUCT: pii-redactor
-- ============================================================================

INSERT INTO entitlement_catalog (id, path, path_level, parent_path, display_name, description, default_grant_status, default_attributes) VALUES
('product_pii_redactor', 'tools.pii-redactor', 'product', 'tools', 'PII Redactor', 'DPDP Act compliant log sanitizer', 'DENY', '{"max_file_upload_bytes": 0}');

-- ============================================================================
-- TIER POLICIES
-- ============================================================================

-- GUEST Tier: Limited access
INSERT INTO tier_policies (id, tier, catalog_path, grant_status, attribute_values, priority) VALUES
-- Hash Generator: Basic access, 800MB limit
('policy_guest_hash_sha256', 'GUEST', 'tools.hash-generator.sha256.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 838860800}', 10),
('policy_guest_hash_sha512', 'GUEST', 'tools.hash-generator.sha512.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 838860800}', 10),
('policy_guest_hash_md5', 'GUEST', 'tools.hash-generator.md5.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 838860800}', 10),
('policy_guest_hash_bcrypt', 'GUEST', 'tools.hash-generator.bcrypt.password-hashing', 'ALLOW', '{"max_cost_factor": 10}', 10),

-- PII Redactor: Denied
('policy_guest_pii', 'GUEST', 'tools.pii-redactor', 'DENY', '{}', 10);

-- FREE Tier: Standard access
INSERT INTO tier_policies (id, tier, catalog_path, grant_status, attribute_values, priority) VALUES
-- Hash Generator: 800MB limit
('policy_free_hash_sha256', 'FREE', 'tools.hash-generator.sha256.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 838860800}', 20),
('policy_free_hash_sha512', 'FREE', 'tools.hash-generator.sha512.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 838860800}', 20),
('policy_free_hash_md5', 'FREE', 'tools.hash-generator.md5.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 838860800}', 20),
('policy_free_hash_bcrypt', 'FREE', 'tools.hash-generator.bcrypt.password-hashing', 'ALLOW', '{"max_cost_factor": 12}', 20),

-- PII Redactor: Allowed with limits
('policy_free_pii', 'FREE', 'tools.pii-redactor', 'ALLOW', '{"max_file_upload_bytes": 10485760}', 20);

-- PRO Tier: Full access
INSERT INTO tier_policies (id, tier, catalog_path, grant_status, attribute_values, priority) VALUES
-- Hash Generator: 10GB limit
('policy_pro_hash_sha256', 'PRO', 'tools.hash-generator.sha256.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 10737418240}', 30),
('policy_pro_hash_sha512', 'PRO', 'tools.hash-generator.sha512.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 10737418240}', 30),
('policy_pro_hash_md5', 'PRO', 'tools.hash-generator.md5.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 10737418240}', 30),
('policy_pro_hash_sha3', 'PRO', 'tools.hash-generator.sha3.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 10737418240}', 30),
('policy_pro_hash_bcrypt', 'PRO', 'tools.hash-generator.bcrypt.password-hashing', 'ALLOW', '{"max_cost_factor": 15}', 30),
('policy_pro_hash_argon2', 'PRO', 'tools.hash-generator.argon2.password-hashing', 'ALLOW', '{"max_memory_kb": 131072}', 30),

-- PII Redactor: Full access
('policy_pro_pii', 'PRO', 'tools.pii-redactor', 'ALLOW', '{"max_file_upload_bytes": 104857600}', 30);

-- ============================================================================
-- EXAMPLE: User Overrides (Referral Rewards, Beta Access, etc.)
-- ============================================================================

-- Example: Give user 'user_123' PRO-level hash generator access for 30 days
-- INSERT INTO user_overrides (id, user_id, catalog_path, grant_status, attribute_values, reason, expires_at) VALUES
-- ('override_user123_hash', 'user_123', 'tools.hash-generator.sha256.file-hashing', 'ALLOW', '{"max_file_upload_bytes": 10737418240}', 'Referral Reward', CURRENT_TIMESTAMP + INTERVAL '30 days');
