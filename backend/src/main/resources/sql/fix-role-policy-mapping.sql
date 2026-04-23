-- Fix role_policy_mapping table to work with existing role_master schema
-- The existing role_master has role_id as VARCHAR, not UUID

-- Drop the problematic table
DROP TABLE IF EXISTS role_policy_mapping CASCADE;

-- Recreate with correct data types
CREATE TABLE IF NOT EXISTS role_policy_mapping (
    mapping_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id VARCHAR(50) NOT NULL REFERENCES role_master(role_id) ON DELETE CASCADE,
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

-- Fix policy_audit_trail table as well
DROP TABLE IF EXISTS policy_audit_trail CASCADE;
CREATE TABLE IF NOT EXISTS policy_audit_trail (
    audit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID REFERENCES policy_master(policy_id) ON DELETE SET NULL,
    user_id UUID REFERENCES user_master(user_id) ON DELETE SET NULL,
    role_id VARCHAR(50) REFERENCES role_master(role_id) ON DELETE SET NULL,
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

-- Create indexes for the fixed tables
CREATE INDEX IF NOT EXISTS idx_role_policy_mapping_role_id ON role_policy_mapping(role_id);
CREATE INDEX IF NOT EXISTS idx_role_policy_mapping_policy_id ON role_policy_mapping(policy_id);
CREATE INDEX IF NOT EXISTS idx_role_policy_mapping_active ON role_policy_mapping(is_active);

CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_policy_id ON policy_audit_trail(policy_id);
CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_user_id ON policy_audit_trail(user_id);
CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_role_id ON policy_audit_trail(role_id);
CREATE INDEX IF NOT EXISTS idx_policy_audit_trail_action ON policy_audit_trail(action_type);

-- Recreate the views that depend on these tables
DROP VIEW IF EXISTS policy_summary_view CASCADE;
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

DROP VIEW IF EXISTS user_policy_effectiveness_view CASCADE;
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

-- Fix the trigger that was missing
CREATE TRIGGER update_role_policy_mapping_updated_at 
    BEFORE UPDATE ON role_policy_mapping 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Verify the fix
SELECT 'Role Policy Mapping Fixed' as status,
       (SELECT COUNT(*) FROM role_policy_mapping) as mapping_count,
       (SELECT COUNT(*) FROM policy_audit_trail) as audit_count;
