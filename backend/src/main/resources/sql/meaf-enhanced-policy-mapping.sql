-- MEAF Enhanced Policy Mapping Schema
-- Advanced authorization system with user profiling, role-based policies, and dynamic policy evaluation

-- Policy Master - Central policy definitions and rules
CREATE TABLE IF NOT EXISTS policy_master (
    policy_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_name VARCHAR(100) NOT NULL UNIQUE,
    policy_code VARCHAR(50) NOT NULL UNIQUE,
    policy_description TEXT,
    policy_type VARCHAR(30) NOT NULL, -- 'ACCESS', 'USAGE', 'QUOTA', 'SECURITY', 'COMPLIANCE'
    policy_level VARCHAR(20) NOT NULL, -- 'DOMAIN', 'PRODUCT', 'SUBPRODUCT', 'SCREEN', 'LAYOUT', 'FEATURE', 'FUNCTION', 'ATTRIBUTE'
    priority INTEGER DEFAULT 100, -- Lower number = higher priority
    is_active BOOLEAN DEFAULT TRUE,
    is_system_policy BOOLEAN DEFAULT FALSE,
    effective_from TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    effective_until TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Policy Rules - Individual rule statements within policies
CREATE TABLE IF NOT EXISTS policy_rules (
    rule_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL REFERENCES policy_master(policy_id) ON DELETE CASCADE,
    rule_name VARCHAR(100) NOT NULL,
    rule_condition JSONB NOT NULL, -- Condition expression in JSON format
    rule_action VARCHAR(50) NOT NULL, -- 'ALLOW', 'DENY', 'LIMIT', 'MODIFY', 'REQUIRE'
    rule_parameters JSONB, -- Parameters for the action
    rule_priority INTEGER DEFAULT 100,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Policy Target Mapping - Maps policies to MEAF hierarchy levels
CREATE TABLE IF NOT EXISTS policy_target_mapping (
    mapping_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL REFERENCES policy_master(policy_id) ON DELETE CASCADE,
    target_type VARCHAR(20) NOT NULL, -- 'DOMAIN', 'PRODUCT', 'SUBPRODUCT', 'SCREEN', 'LAYOUT', 'FEATURE', 'FUNCTION', 'ATTRIBUTE'
    target_id UUID NOT NULL, -- Reference to the specific hierarchy level
    target_path TEXT, -- Full MEAF path for hierarchical targeting
    is_inclusive BOOLEAN DEFAULT TRUE, -- TRUE for include, FALSE for exclude
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(policy_id, target_type, target_id)
);

-- User Profile Master - Enhanced user profiling for authorization
CREATE TABLE IF NOT EXISTS user_profile_master (
    profile_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    profile_name VARCHAR(100) NOT NULL,
    profile_type VARCHAR(30) NOT NULL, -- 'BEHAVIORAL', 'SECURITY', 'BUSINESS', 'COMPLIANCE', 'PREFERENCE'
    profile_data JSONB NOT NULL, -- Flexible profile data structure
    confidence_score NUMERIC(5,2) DEFAULT 0.0, -- 0.00-1.00 confidence in profile accuracy
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, profile_type)
);

-- User Behavior Profile - Tracks user behavior patterns
CREATE TABLE IF NOT EXISTS user_behavior_profile (
    behavior_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    behavior_type VARCHAR(50) NOT NULL, -- 'FREQUENCY', 'PREFERENCE', 'RISK', 'USAGE_PATTERN', 'TIME_PATTERN'
    behavior_data JSONB NOT NULL, -- Behavior metrics and patterns
    confidence_score NUMERIC(5,2) DEFAULT 0.0,
    last_analyzed TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    analysis_window_days INTEGER DEFAULT 30,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, behavior_type)
);

-- Risk Assessment Profile - User risk scoring and assessment
CREATE TABLE IF NOT EXISTS user_risk_profile (
    risk_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    overall_risk_score NUMERIC(5,2) DEFAULT 0.0, -- 0.00-1.00 risk score
    security_risk_score NUMERIC(5,2) DEFAULT 0.0,
    compliance_risk_score NUMERIC(5,2) DEFAULT 0.0,
    business_risk_score NUMERIC(5,2) DEFAULT 0.0,
    risk_factors JSONB, -- Individual risk factors and weights
    risk_level VARCHAR(20) DEFAULT 'LOW', -- 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
    last_assessed TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    assessment_method VARCHAR(50), -- 'AUTOMATED', 'MANUAL', 'HYBRID'
    assessor_id UUID REFERENCES user_master(user_id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id)
);

-- Role Policy Mapping - Advanced role-based policy assignments
CREATE TABLE IF NOT EXISTS role_policy_mapping (
    mapping_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id UUID NOT NULL REFERENCES role_master(role_id) ON DELETE CASCADE,
    policy_id UUID NOT NULL REFERENCES policy_master(policy_id) ON DELETE CASCADE,
    mapping_type VARCHAR(20) NOT NULL, -- 'GRANT', 'DENY', 'MODIFY', 'CONDITIONAL'
    mapping_conditions JSONB, -- Conditions for policy application
    priority INTEGER DEFAULT 100,
    is_active BOOLEAN DEFAULT TRUE,
    effective_from TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    effective_until TIMESTAMP WITH TIME ZONE,
    created_by UUID REFERENCES user_master(user_id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_id, policy_id)
);

-- User Policy Assignment - Direct policy assignments to users
CREATE TABLE IF NOT EXISTS user_policy_assignment (
    assignment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    policy_id UUID NOT NULL REFERENCES policy_master(policy_id) ON DELETE CASCADE,
    assignment_type VARCHAR(20) NOT NULL, -- 'GRANT', 'DENY', 'MODIFY', 'TEMPORARY'
    assignment_conditions JSONB, -- Conditions for assignment
    priority INTEGER DEFAULT 100,
    is_active BOOLEAN DEFAULT TRUE,
    effective_from TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    effective_until TIMESTAMP WITH TIME ZONE,
    assigned_by UUID REFERENCES user_master(user_id),
    assignment_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, policy_id)
);

-- Policy Evaluation Cache - Cached policy evaluation results
CREATE TABLE IF NOT EXISTS policy_evaluation_cache (
    cache_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cache_key VARCHAR(255) NOT NULL UNIQUE, -- Composite key for lookup
    user_id UUID REFERENCES user_master(user_id) ON DELETE CASCADE,
    policy_id UUID REFERENCES policy_master(policy_id) ON DELETE CASCADE,
    meaf_path TEXT,
    evaluation_result JSONB NOT NULL, -- Policy evaluation result
    evaluation_score NUMERIC(5,2), -- Confidence in evaluation
    evaluated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    cache_hit_count INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Policy Audit Trail - Comprehensive policy audit logging
CREATE TABLE IF NOT EXISTS policy_audit_trail (
    audit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID REFERENCES policy_master(policy_id) ON DELETE SET NULL,
    user_id UUID REFERENCES user_master(user_id) ON DELETE SET NULL,
    role_id UUID REFERENCES role_master(role_id) ON DELETE SET NULL,
    action_type VARCHAR(50) NOT NULL, -- 'EVALUATION', 'ASSIGNMENT', 'MODIFICATION', 'EXPIRATION'
    action_details JSONB NOT NULL,
    evaluation_result JSONB, -- For evaluation actions
    decision VARCHAR(20), -- 'ALLOW', 'DENY', 'MODIFY', 'REQUIRE'
    decision_reason TEXT,
    processing_time_ms INTEGER,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Policy Conflict Resolution - Policy conflict tracking and resolution
CREATE TABLE IF NOT EXISTS policy_conflict_resolution (
    conflict_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES user_master(user_id) ON DELETE CASCADE,
    meaf_path TEXT NOT NULL,
    conflicting_policies JSONB NOT NULL, -- Array of conflicting policy IDs
    conflict_type VARCHAR(50) NOT NULL, -- 'PRIORITY', 'CONDITION', 'ACTION', 'SCOPE'
    conflict_description TEXT,
    resolution_strategy VARCHAR(50), -- 'HIGHEST_PRIORITY', 'MOST_RESTRICTIVE', 'LEAST_RESTRICTIVE', 'CUSTOM'
    resolution_result JSONB, -- Final resolution details
    resolved_by UUID REFERENCES user_master(user_id),
    resolved_at TIMESTAMP WITH TIME ZONE,
    is_resolved BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_policy_master_type ON policy_master(policy_type);
CREATE INDEX IF NOT EXISTS idx_policy_master_level ON policy_master(policy_level);
CREATE INDEX IF NOT EXISTS idx_policy_master_active ON policy_master(is_active);
CREATE INDEX IF NOT EXISTS idx_policy_rules_policy_id ON policy_rules(policy_id);
CREATE INDEX IF NOT EXISTS idx_policy_rules_action ON policy_rules(rule_action);
CREATE INDEX IF NOT EXISTS idx_policy_target_mapping_policy_id ON policy_target_mapping(policy_id);
CREATE INDEX IF NOT EXISTS idx_policy_target_mapping_target ON policy_target_mapping(target_type, target_id);
CREATE INDEX IF NOT EXISTS idx_user_profile_master_user_id ON user_profile_master(user_id);
CREATE INDEX IF NOT EXISTS idx_user_profile_master_type ON user_profile_master(profile_type);
CREATE INDEX IF NOT EXISTS idx_user_behavior_profile_user_id ON user_behavior_profile(user_id);
CREATE INDEX IF NOT EXISTS idx_user_behavior_profile_type ON user_behavior_profile(behavior_type);
CREATE INDEX IF NOT EXISTS idx_user_risk_profile_user_id ON user_risk_profile(user_id);
CREATE INDEX IF NOT EXISTS idx_user_risk_profile_risk_level ON user_risk_profile(risk_level);
CREATE INDEX IF NOT EXISTS idx_role_policy_mapping_role_id ON role_policy_mapping(role_id);
CREATE INDEX IF NOT EXISTS idx_role_policy_mapping_policy_id ON role_policy_mapping(policy_id);
CREATE INDEX IF NOT EXISTS idx_user_policy_assignment_user_id ON user_policy_assignment(user_id);
CREATE INDEX IF NOT EXISTS idx_user_policy_assignment_policy_id ON user_policy_assignment(policy_id);
CREATE INDEX IF NOT EXISTS idx_policy_evaluation_cache_key ON policy_evaluation_cache(cache_key);
CREATE INDEX IF NOT EXISTS idx_policy_evaluation_cache_user_id ON policy_evaluation_cache(user_id);
CREATE INDEX IF NOT EXISTS idx_policy_evaluation_cache_expires ON policy_evaluation_cache(expires_at);
CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_policy_id ON policy_audit_trail(policy_id);
CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_user_id ON policy_audit_trail(user_id);
CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_action ON policy_audit_trail(action_type);
CREATE INDEX IF NOT EXISTS idx_policy_conflict_resolution_user_id ON policy_conflict_resolution(user_id);
CREATE INDEX IF NOT EXISTS idx_policy_conflict_resolution_path ON policy_conflict_resolution(meaf_path);
CREATE INDEX IF NOT EXISTS idx_policy_conflict_resolution_resolved ON policy_conflict_resolution(is_resolved);

-- Create views for policy analysis
CREATE OR REPLACE VIEW policy_summary_view AS
SELECT 
    pm.policy_id,
    pm.policy_name,
    pm.policy_code,
    pm.policy_type,
    pm.policy_level,
    pm.priority,
    pm.is_active,
    COUNT(DISTINCT ptm.target_id) as target_count,
    COUNT(DISTINCT rpm.role_id) as role_count,
    COUNT(DISTINCT upa.user_id) as user_count,
    COUNT(pr.rule_id) as rule_count,
    CURRENT_TIMESTAMP as calculated_at
FROM policy_master pm
LEFT JOIN policy_target_mapping ptm ON pm.policy_id = ptm.policy_id
LEFT JOIN role_policy_mapping rpm ON pm.policy_id = rpm.policy_id
LEFT JOIN user_policy_assignment upa ON pm.policy_id = upa.policy_id
LEFT JOIN policy_rules pr ON pm.policy_id = pr.policy_id
GROUP BY pm.policy_id, pm.policy_name, pm.policy_code, pm.policy_type, pm.policy_level, pm.priority, pm.is_active;

CREATE OR REPLACE VIEW user_policy_effectiveness_view AS
SELECT 
    um.user_id,
    um.email,
    COUNT(DISTINCT upa.policy_id) as direct_policies,
    COUNT(DISTINCT rpm.policy_id) as role_policies,
    COUNT(DISTINCT urp.risk_id) as risk_profiles,
    COALESCE(urp.overall_risk_score, 0.0) as risk_score,
    COALESCE(urp.risk_level, 'LOW') as risk_level,
    COUNT(DISTINCT upa.assignment_id) as total_assignments,
    COUNT(CASE WHEN upa.is_active = TRUE THEN 1 END) as active_assignments,
    CURRENT_TIMESTAMP as calculated_at
FROM user_master um
LEFT JOIN user_policy_assignment upa ON um.user_id = upa.user_id
LEFT JOIN user_role ur ON um.user_id = ur.user_id AND ur.is_active = TRUE
LEFT JOIN role_policy_mapping rpm ON ur.role_id = rpm.role_id AND rpm.is_active = TRUE
LEFT JOIN user_risk_profile urp ON um.user_id = urp.user_id
GROUP BY um.user_id, um.email, urp.overall_risk_score, urp.risk_level;

-- Advanced policy evaluation functions
CREATE OR REPLACE FUNCTION evaluate_user_policy(
    p_user_id UUID,
    p_meaf_path TEXT,
    p_action VARCHAR DEFAULT 'ACCESS',
    p_context JSONB DEFAULT '{}'::jsonb
) RETURNS JSONB AS $$
DECLARE
    v_result JSONB;
    v_cache_key VARCHAR(255);
    v_cached_result JSONB;
    v_user_risk NUMERIC(5,2);
    v_user_roles UUID[];
    v_policies JSONB[] := ARRAY[]::jsonb[];
    v_final_decision JSONB;
BEGIN
    -- Build cache key
    v_cache_key := p_user_id::TEXT || '|' || p_meaf_path || '|' || p_action;
    
    -- Check cache first
    SELECT evaluation_result INTO v_cached_result
    FROM policy_evaluation_cache 
    WHERE cache_key = v_cache_key 
    AND expires_at > CURRENT_TIMESTAMP
    LIMIT 1;
    
    IF v_cached_result IS NOT NULL THEN
        -- Update cache hit count
        UPDATE policy_evaluation_cache 
        SET cache_hit_count = cache_hit_count + 1 
        WHERE cache_key = v_cache_key;
        
        RETURN v_cached_result;
    END IF;
    
    -- Get user risk profile
    SELECT COALESCE(overall_risk_score, 0.0) INTO v_user_risk
    FROM user_risk_profile 
    WHERE user_id = p_user_id;
    
    -- Get user roles
    SELECT ARRAY_AGG(role_id) INTO v_user_roles
    FROM user_role 
    WHERE user_id = p_user_id AND is_active = TRUE;
    
    -- Collect applicable policies
    -- 1. Direct user policies
    SELECT jsonb_build_object(
        'policy_id', pa.policy_id::TEXT,
        'type', 'DIRECT',
        'priority', pa.priority,
        'conditions', pa.assignment_conditions,
        'action', pa.assignment_type
    ) INTO v_policies[1]
    FROM user_policy_assignment pa
    JOIN policy_master pm ON pa.policy_id = pm.policy_id
    WHERE pa.user_id = p_user_id 
    AND pa.is_active = TRUE 
    AND pm.is_active = TRUE
    AND (pa.effective_until IS NULL OR pa.effective_until > CURRENT_TIMESTAMP);
    
    -- 2. Role-based policies
    -- (This would be expanded with more complex logic in a real implementation)
    
    -- Evaluate policies against user profile and context
    -- Simplified evaluation logic - would be more complex in production
    v_final_decision := jsonb_build_object(
        'decision', CASE 
            WHEN v_user_risk > 0.8 THEN 'DENY'
            WHEN array_length(v_policies, 1) > 0 THEN 'ALLOW'
            ELSE 'DENY'
        END,
        'reason', CASE 
            WHEN v_user_risk > 0.8 THEN 'HIGH_RISK_USER'
            WHEN array_length(v_policies, 1) > 0 THEN 'POLICY_GRANTED'
            ELSE 'NO_APPLICABLE_POLICY'
        END,
        'risk_score', v_user_risk,
        'policies_applied', array_length(v_policies, 1),
        'user_roles', v_user_roles,
        'evaluated_at', CURRENT_TIMESTAMP,
        'cache_expires', CURRENT_TIMESTAMP + INTERVAL '1 hour'
    );
    
    -- Cache the result
    INSERT INTO policy_evaluation_cache (
        cache_key, user_id, policy_id, meaf_path, 
        evaluation_result, evaluation_score, expires_at
    ) VALUES (
        v_cache_key, p_user_id, NULL, p_meaf_path,
        v_final_decision, 0.95, CURRENT_TIMESTAMP + INTERVAL '1 hour'
    );
    
    -- Log the evaluation
    INSERT INTO policy_audit_trail (
        policy_id, user_id, action_type, action_details, 
        decision, decision_reason, processing_time_ms
    ) VALUES (
        NULL, p_user_id, 'EVALUATION', 
        jsonb_build_object('meaf_path', p_meaf_path, 'action', p_action, 'context', p_context),
        (v_final_decision->>'decision'), (v_final_decision->>'reason'), 10
    );
    
    RETURN v_final_decision;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION resolve_policy_conflict(
    p_user_id UUID,
    p_meaf_path TEXT,
    p_conflicting_policies JSONB
) RETURNS JSONB AS $$
DECLARE
    v_resolution JSONB;
    v_user_risk NUMERIC(5,2);
    v_resolution_strategy VARCHAR(50) := 'HIGHEST_PRIORITY';
BEGIN
    -- Get user risk profile for context
    SELECT COALESCE(overall_risk_score, 0.0) INTO v_user_risk
    FROM user_risk_profile 
    WHERE user_id = p_user_id;
    
    -- Resolution logic based on strategy
    -- This would be more sophisticated in production
    v_resolution := jsonb_build_object(
        'strategy', v_resolution_strategy,
        'resolved_policy', (p_conflicting_policies->>0), -- Simplified: take first policy
        'reason', 'HIGHEST_PRIORITY_RESOLUTION',
        'user_risk_context', v_user_risk,
        'resolved_at', CURRENT_TIMESTAMP
    );
    
    -- Log the conflict resolution
    INSERT INTO policy_conflict_resolution (
        user_id, meaf_path, conflicting_policies, 
        conflict_type, resolution_strategy, resolution_result, is_resolved
    ) VALUES (
        p_user_id, p_meaf_path, p_conflicting_policies,
        'PRIORITY', v_resolution_strategy, v_resolution, TRUE
    );
    
    RETURN v_resolution;
END;
$$ LANGUAGE plpgsql;

-- Triggers for updated_at timestamps
CREATE TRIGGER update_policy_master_updated_at 
    BEFORE UPDATE ON policy_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_policy_rules_updated_at 
    BEFORE UPDATE ON policy_rules 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_profile_master_updated_at 
    BEFORE UPDATE ON user_profile_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_behavior_profile_updated_at 
    BEFORE UPDATE ON user_behavior_profile 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_risk_profile_updated_at 
    BEFORE UPDATE ON user_risk_profile 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_role_policy_mapping_updated_at 
    BEFORE UPDATE ON role_policy_mapping 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_policy_assignment_updated_at 
    BEFORE UPDATE ON user_policy_assignment 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
