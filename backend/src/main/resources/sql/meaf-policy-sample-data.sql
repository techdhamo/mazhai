-- MEAF Policy Sample Data
-- Creates sample policies, user profiles, and role mappings for enhanced authorization

-- Sample Policies
INSERT INTO policy_master (policy_id, policy_name, policy_code, policy_description, policy_type, policy_level, priority, is_active, is_system_policy) VALUES
-- Access Control Policies
('550e8400-e29b-41d4-a716-446655440500', 'Guest Access Policy', 'GUEST_ACCESS', 'Basic access policy for guest users', 'ACCESS', 'DOMAIN', 200, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440510', 'Free Tier Access Policy', 'FREE_ACCESS', 'Standard access policy for free tier users', 'ACCESS', 'PRODUCT', 150, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440520', 'Pro Tier Access Policy', 'PRO_ACCESS', 'Enhanced access policy for pro tier users', 'ACCESS', 'FUNCTION', 100, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440530', 'Admin Access Policy', 'ADMIN_ACCESS', 'Full access policy for administrators', 'ACCESS', 'ATTRIBUTE', 50, TRUE, TRUE),

-- Usage Limit Policies
('550e8400-e29b-41d4-a716-446655440540', 'Guest Usage Limits', 'GUEST_LIMITS', 'Usage limits for guest users', 'USAGE', 'FUNCTION', 200, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440550', 'Free Usage Limits', 'FREE_LIMITS', 'Usage limits for free tier users', 'USAGE', 'FUNCTION', 150, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440560', 'Pro Usage Limits', 'PRO_LIMITS', 'Usage limits for pro tier users', 'USAGE', 'FUNCTION', 100, TRUE, TRUE),

-- Security Policies
('550e8400-e29b-41d4-a716-446655440570', 'High Risk User Restrictions', 'HIGH_RISK_RESTRICT', 'Restrictions for high-risk users', 'SECURITY', 'DOMAIN', 10, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440580', 'Compliance Policy', 'COMPLIANCE_POLICY', 'GDPR/CCPA compliance requirements', 'COMPLIANCE', 'PRODUCT', 20, TRUE, TRUE),

-- Quota Policies
('550e8400-e29b-41d4-a716-446655440590', 'API Quota Policy', 'API_QUOTA', 'API usage quotas by tier', 'QUOTA', 'FUNCTION', 150, TRUE, TRUE),
('550e8400-e29b-41d4-a716-446655440600', 'Storage Quota Policy', 'STORAGE_QUOTA', 'Storage usage quotas by tier', 'QUOTA', 'ATTRIBUTE', 150, TRUE, TRUE)
ON CONFLICT (policy_id) DO NOTHING;

-- Policy Rules
INSERT INTO policy_rules (rule_id, policy_id, rule_name, rule_condition, rule_action, rule_parameters, rule_priority, is_active) VALUES
-- Guest Access Rules
('550e8400-e29b-41d4-a716-446655440700', '550e8400-e29b-41d4-a716-446655440500', 'Guest Domain Access', '{"user_tier": "GUEST", "domain": "tools"}', 'ALLOW', '{"max_requests_per_hour": 50}', 100, TRUE),
('550e8400-e29b-41d4-a716-446655440710', '550e8400-e29b-41d4-a716-446655440500', 'Guest Function Limits', '{"user_tier": "GUEST", "function_type": "hash"}', 'LIMIT', '{"max_input_chars": 1000, "max_file_size_mb": 1}', 100, TRUE),

-- Free Tier Access Rules
('550e8400-e29b-41d4-a716-446655440720', '550e8400-e29b-41d4-a716-446655440510', 'Free Product Access', '{"user_tier": "FREE", "product": "hash-generator"}', 'ALLOW', '{"max_requests_per_hour": 1000}', 100, TRUE),
('550e8400-e29b-41d4-a716-446655440730', '550e8400-e29b-41d4-a716-446655440510', 'Free Function Limits', '{"user_tier": "FREE", "function_type": "hash"}', 'LIMIT', '{"max_input_chars": 100000, "max_file_size_mb": 10}', 100, TRUE),

-- Pro Tier Access Rules
('550e8400-e29b-41d4-a716-446655440740', '550e8400-e29b-41d4-a716-446655440520', 'Pro Full Access', '{"user_tier": "PRO"}', 'ALLOW', '{"max_requests_per_hour": 10000}', 100, TRUE),
('550e8400-e29b-41d4-a716-446655440750', '550e8400-e29b-41d4-a716-446655440520', 'Pro Batch Processing', '{"user_tier": "PRO", "function": "batch"}', 'ALLOW', '{"max_batch_size": 100, "parallel_processing": true}', 100, TRUE),

-- Security Rules
('550e8400-e29b-41d4-a716-446655440760', '550e8400-e29b-41d4-a716-446655440570', 'High Risk Restrictions', '{"risk_score": {"$gt": 0.8}}', 'DENY', '{"reason": "HIGH_RISK_USER"}', 10, TRUE),
('550e8400-e29b-41d4-a716-446655440770', '550e8400-e29b-41d4-a716-446655440570', 'Medium Risk Monitoring', '{"risk_score": {"$gt": 0.5, "$lte": 0.8}}', 'MODIFY', '{"additional_verification": true, "audit_level": "HIGH"}', 50, TRUE),

-- Quota Rules
('550e8400-e29b-41d4-a716-446655440780', '550e8400-e29b-41d4-a716-446655440590', 'API Quota Enforcement', '{"api_calls": {"$gt": "tier_quota"}}', 'LIMIT', '{"action": "THROTTLE", "retry_after": 3600}', 100, TRUE),
('550e8400-e29b-41d4-a716-446655440790', '550e8400-e29b-41d4-a716-446655440600', 'Storage Quota Enforcement', '{"storage_used": {"$gt": "tier_quota"}}', 'DENY', '{"reason": "STORAGE_QUOTA_EXCEEDED"}', 100, TRUE)
ON CONFLICT (rule_id) DO NOTHING;

-- Policy Target Mapping - Map policies to MEAF hierarchy
INSERT INTO policy_target_mapping (mapping_id, policy_id, target_type, target_id, target_path, is_inclusive) VALUES
-- Domain-level mappings
('550e8400-e29b-41d4-a716-446655440800', '550e8400-e29b-41d4-a716-446655440500', 'DOMAIN', '550e8400-e29b-41d4-a716-446655440100', 'tools', TRUE),
('550e8400-e29b-41d4-a716-446655440810', '550e8400-e29b-41d4-a716-446655440570', 'DOMAIN', '550e8400-e29b-41d4-a716-446655440100', 'tools', TRUE),
('550e8400-e29b-41d4-a716-446655440820', '550e8400-e29b-41d4-a716-446655440580', 'DOMAIN', '550e8400-e29b-41d4-a716-446655440100', 'tools', TRUE),

-- Product-level mappings
('550e8400-e29b-41d4-a716-446655440830', '550e8400-e29b-41d4-a716-446655440510', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440200', 'tools.hash-generator', TRUE),
('550e8400-e29b-41d4-a716-446655440840', '550e8400-e29b-41d4-a716-446655440520', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440200', 'tools.hash-generator', TRUE),
('550e8400-e29b-41d4-a716-446655440850', '550e8400-e29b-41d4-a716-446655440590', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440200', 'tools.hash-generator', TRUE),

-- Function-level mappings
('550e8400-e29b-41d4-a716-446655440860', '550e8400-e29b-41d4-a716-446655440540', 'FUNCTION', '550e8400-e29b-41d4-a716-446655440700', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash', TRUE),
('550e8400-e29b-41d4-a716-446655440870', '550e8400-e29b-41d4-a716-446655440550', 'FUNCTION', '550e8400-e29b-41d4-a716-446655440700', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash', TRUE),
('550e8400-e29b-41d4-a716-446655440880', '550e8400-e29b-41d4-a716-446655440560', 'FUNCTION', '550e8400-e29b-41d4-a716-446655440700', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash', TRUE),
('550e8400-e29b-41d4-a716-446655440890', '550e8400-e29b-41d4-a716-446655440750', 'FUNCTION', '550e8400-e29b-41d4-a716-446655440730', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash', TRUE),

-- Attribute-level mappings
('550e8400-e29b-41d4-a716-446655440900', '550e8400-e29b-41d4-a716-446655440600', 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440800', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash.max_input_length', TRUE),
('550e8400-e29b-41d4-a716-446655440910', '550e8400-e29b-41d4-a716-446655440600', 'ATTRIBUTE', '550e8400-e29b-41d4-a716-446655440820', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash.max_file_size_mb', TRUE)
ON CONFLICT (mapping_id) DO NOTHING;

-- User Profile Data for Admin User
INSERT INTO user_profile_master (profile_id, user_id, profile_name, profile_type, profile_data, confidence_score, is_active) VALUES
('550e8400-e29b-41d4-a716-446655440a00', '550e8400-e29b-41d4-a716-446655440001', 'Admin Security Profile', 'SECURITY', '{"clearance_level": "TOP_SECRET", "access_categories": ["ALL"], "special_permissions": ["SYSTEM_ADMIN", "USER_MANAGEMENT", "POLICY_OVERRIDE"]}', 1.0, TRUE),
('550e8400-e29b-41d4-a716-446655440a10', '550e8400-e29b-41d4-a716-446655440001', 'Admin Business Profile', 'BUSINESS', '{"department": "IT", "cost_center": "ENGINEERING", "budget_authority": 100000, "approval_level": "LEVEL_5"}}', 0.95, TRUE),
('550e8400-e29b-41d4-a716-446655440a20', '550e8400-e29b-41d4-a716-446655440001', 'Admin Compliance Profile', 'COMPLIANCE', '{"gdpr_training": true, "ccpa_training": true, "data_classification": "CONFIDENTIAL", "audit_clearance": true}', 0.98, TRUE),
('550e8400-e29b-41d4-a716-446655440a30', '550e8400-e29b-41d4-a716-446655440001', 'Admin Preference Profile', 'PREFERENCE', '{"ui_theme": "DARK", "language": "en", "timezone": "UTC", "notification_level": "ALL", "dashboard_layout": "ADVANCED"}}', 0.90, TRUE)
ON CONFLICT (user_id, profile_type) DO NOTHING;

-- User Behavior Profile for Admin User
INSERT INTO user_behavior_profile (behavior_id, user_id, behavior_type, behavior_data, confidence_score, analysis_window_days) VALUES
('550e8400-e29b-41d4-a716-446655440b00', '550e8400-e29b-41d4-a716-446655440001', 'USAGE_PATTERN', '{"peak_hours": ["09:00-17:00"], "preferred_tools": ["hash-generator", "jwt-decoder"], "session_duration_avg": 45, "feature_usage": {"text_hashing": 85, "file_hashing": 15}}', 0.85, 30),
('550e8400-e29b-41d4-a716-446655440b10', '550e8400-e29b-41d4-a716-446655440001', 'FREQUENCY', '{"daily_logins": 1.0, "weekly_active_days": 5, "monthly_sessions": 20, "feature_adoption_rate": 0.8}}', 0.90, 30),
('550e8400-e29b-41d4-a716-446655440b20', '550e8400-e29b-41d4-a716-446655440001', 'TIME_PATTERN', '{"login_times": ["09:15", "14:30", "16:45"], "session_duration_distribution": {"short": 0.2, "medium": 0.6, "long": 0.2}, "weekend_usage": 0.1}}', 0.80, 30)
ON CONFLICT (user_id, behavior_type) DO NOTHING;

-- User Risk Profile for Admin User
INSERT INTO user_risk_profile (risk_id, user_id, overall_risk_score, security_risk_score, compliance_risk_score, business_risk_score, risk_factors, risk_level, assessment_method) VALUES
('550e8400-e29b-41d4-a716-446655440c00', '550e8400-e29b-41d4-a716-446655440001', 0.05, 0.02, 0.01, 0.02, '{"failed_login_attempts": 0, "suspicious_activities": 0, "data_access_anomalies": 0, "policy_violations": 0, "privileged_access_usage": 0.8}', 'LOW', 'AUTOMATED')
ON CONFLICT (user_id) DO NOTHING;

-- Role Policy Mapping - Map policies to roles
INSERT INTO role_policy_mapping (mapping_id, role_id, policy_id, mapping_type, mapping_conditions, priority, is_active) VALUES
('550e8400-e29b-41d4-a716-446655440d00', 'admin-role-id', '550e8400-e29b-41d4-a716-446655440520', 'GRANT', '{"override_restrictions": true}', 10, TRUE),
('550e8400-e29b-41d4-a716-446655440d10', 'admin-role-id', '550e8400-e29b-41d4-a716-446655440570', 'MODIFY', '{"exempt_from_restrictions": true}', 10, TRUE),
('550e8400-e29b-41d4-a716-446655440d20', 'admin-role-id', '550e8400-e29b-41d4-a716-446655440590', 'GRANT', '{"unlimited_quota": true}', 10, TRUE),
('550e8400-e29b-41d4-a716-446655440d30', 'admin-role-id', '550e8400-e29b-41d4-a716-446655440600', 'GRANT', '{"unlimited_storage": true}', 10, TRUE)
ON CONFLICT (role_id, policy_id) DO NOTHING;

-- User Policy Assignment - Direct policy assignments for admin
INSERT INTO user_policy_assignment (assignment_id, user_id, policy_id, assignment_type, assignment_conditions, priority, is_active, assigned_by, assignment_reason) VALUES
('550e8400-e29b-41d4-a716-446655440e00', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440520', 'GRANT', '{"system_admin": true}', 5, TRUE, '550e8400-e29b-41d4-a716-446655440001', 'System administrator access'),
('550e8400-e29b-41d4-a716-446655440e10', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440580', 'GRANT', '{"compliance_officer": true}', 5, TRUE, '550e8400-e29b-41d4-a716-446655440001', 'Compliance oversight access')
ON CONFLICT (user_id, policy_id) DO NOTHING;

-- Sample Policy Evaluation Cache entries
INSERT INTO policy_evaluation_cache (cache_id, cache_key, user_id, policy_id, meaf_path, evaluation_result, evaluation_score, expires_at) VALUES
('550e8400-e29b-41d4-a716-446655440f00', '550e8400-e29b-41d4-a716-446655440001|tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash|ACCESS', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440520', 'tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash', '{"decision": "ALLOW", "reason": "PRO_POLICY_GRANTED", "risk_score": 0.05, "policies_applied": 3, "user_roles": ["admin-role-id"], "evaluated_at": "2026-03-29T02:05:00Z", "cache_expires": "2026-03-29T03:05:00Z"}', 0.98, CURRENT_TIMESTAMP + INTERVAL '1 hour')
ON CONFLICT (cache_key) DO NOTHING;

-- Sample Policy Audit Trail entries
INSERT INTO policy_audit_trail (audit_id, policy_id, user_id, role_id, action_type, action_details, decision, decision_reason, processing_time_ms, ip_address) VALUES
('550e8400-e29b-41d4-a716-446655441000', '550e8400-e29b-41d4-a716-446655440520', '550e8400-e29b-41d4-a716-446655440001', 'admin-role-id', 'EVALUATION', '{"meaf_path": "tools.hash-generator.sha256.main-workspace.basic-panel.text-hashing.sha256_text_hash", "action": "ACCESS", "context": {"user_agent": "Mozilla/5.0", "timestamp": "2026-03-29T02:05:00Z"}}', 'ALLOW', 'PRO_POLICY_GRANTED', 15, '127.0.0.1'),
('550e8400-e29b-41d4-a716-446655441010', '550e8400-e29b-41d4-a716-446655440590', '550e8400-e29b-41d4-a716-446655440001', NULL, 'ASSIGNMENT', '{"assignment_type": "GRANT", "conditions": {"system_admin": true}}', 'GRANT', 'System administrator access', 8, '127.0.0.1')
ON CONFLICT DO NOTHING;

-- Verify the policy setup
SELECT 'MEAF Policy Sample Data Created' as status,
       (SELECT COUNT(*) FROM policy_master) as total_policies,
       (SELECT COUNT(*) FROM policy_rules) as total_rules,
       (SELECT COUNT(*) FROM policy_target_mapping) as total_mappings,
       (SELECT COUNT(*) FROM user_profile_master) as user_profiles,
       (SELECT COUNT(*) FROM role_policy_mapping) as role_mappings,
       (SELECT COUNT(*) FROM user_policy_assignment) as user_assignments;
