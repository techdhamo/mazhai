-- Enhanced Audit Master with MEAF Integration
-- Updates audit table to include MEAF details and improved error event binding

-- Drop existing audit_master and recreate with enhanced structure
DROP TABLE IF EXISTS audit_master CASCADE;
DROP TABLE IF EXISTS audit_error_events CASCADE;

-- Enhanced audit_master table with MEAF integration
CREATE TABLE audit_master (
    audit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- User identification (null for guests)
    user_id UUID,
    session_id VARCHAR(255), -- For guest tracking
    
    -- Core activity information
    activity_type VARCHAR(50) NOT NULL, -- GUEST_VISIT, LOGIN, REGISTER, TOOL_USAGE, CONTENT_VIEW, etc.
    activity_category VARCHAR(30) NOT NULL, -- AUTH, TOOLS, CONTENT, SYSTEM
    activity_subcategory VARCHAR(50), -- Specific sub-activities
    
    -- Entity information
    entity_type VARCHAR(50), -- USER, TOOL, BLOG, TUTORIAL, PRODUCT
    entity_id VARCHAR(255), -- ID of the entity
    entity_name VARCHAR(255), -- Human-readable name
    
    -- Activity details
    action VARCHAR(100) NOT NULL, -- Primary action performed
    description TEXT, -- Detailed description
    result VARCHAR(20), -- SUCCESS, FAILURE, PARTIAL, ERROR
    
    -- MEAF Integration - Hierarchy path and entitlements
    meaf_entitlement_path TEXT, -- Full MEAF path: tools.hash.sha256.execute
    meaf_domain_slug VARCHAR(50), -- Domain: tools, learn, blog
    meaf_product_slug VARCHAR(50), -- Product: hash-generator, jwt-decoder
    meaf_subproduct_slug VARCHAR(50), -- SubProduct: sha256, bcrypt
    meaf_screen_slug VARCHAR(50), -- Screen: main-workspace
    meaf_layout_slug VARCHAR(50), -- Layout: basic-panel
    meaf_feature_slug VARCHAR(50), -- Feature: text-hashing
    meaf_function_slug VARCHAR(50), -- Function: sha256_text_hash
    meaf_attribute_slug VARCHAR(50), -- Attribute: max_input_length
    
    -- MEAF Access Control
    meaf_tier_id INTEGER, -- User's tier during activity
    meaf_tier_name VARCHAR(20), -- GUEST, FREE, PRO, PREMIUM
    meaf_access_granted BOOLEAN, -- Whether access was granted
    meaf_entitlement_overridden BOOLEAN, -- Whether entitlement was overridden
    meaf_role_ids UUID[], -- User roles during activity
    meaf_feature_flags TEXT[], -- Active feature flags
    
    -- Primary attributes (activity-specific)
    primary_attributes JSONB, -- Key attributes of the activity
    secondary_attributes JSONB, -- Additional context
    
    -- Standard metadata
    ip_address VARCHAR(45),
    user_agent TEXT,
    device_fingerprint VARCHAR(255),
    referrer VARCHAR(500),
    
    -- Geographic information
    country VARCHAR(2), -- ISO country code
    region VARCHAR(100),
    city VARCHAR(100),
    
    -- Timing information
    duration_ms INTEGER, -- Activity duration in milliseconds
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- System information
    server_instance VARCHAR(100),
    request_id VARCHAR(255),
    
    -- Security and compliance
    risk_score INTEGER DEFAULT 0, -- 0-100 risk assessment
    compliance_flags TEXT[], -- GDPR, CCPA, etc. flags
    
    -- Performance metrics
    response_time_ms INTEGER,
    memory_usage_mb INTEGER,
    cpu_usage_percent NUMERIC(5,2),
    
    -- Business metrics
    tier_at_time VARCHAR(20), -- User's tier during activity
    entitlements_used TEXT[], -- Entitlements utilized
    
    -- Error event binding
    error_event_id UUID, -- Reference to detailed error event
    has_error BOOLEAN DEFAULT FALSE, -- Whether this record has associated error
    error_severity VARCHAR(20), -- LOW, MEDIUM, HIGH, CRITICAL
    error_category VARCHAR(50), -- SYSTEM, USER, SECURITY, BUSINESS
    error_count INTEGER DEFAULT 0, -- Number of error occurrences
    
    -- Foreign key constraints
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE SET NULL
);

-- Separate error events table for detailed error tracking
CREATE TABLE audit_error_events (
    error_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Link to main audit record
    audit_id UUID NOT NULL REFERENCES audit_master(audit_id) ON DELETE CASCADE,
    
    -- Error details
    error_type VARCHAR(100) NOT NULL, -- Exception class name
    error_message TEXT NOT NULL, -- Full error message
    error_code VARCHAR(50), -- Application error code
    error_stack_trace TEXT, -- Full stack trace
    error_context JSONB, -- Additional error context
    
    -- Error classification
    error_category VARCHAR(50) NOT NULL, -- SYSTEM, USER, SECURITY, BUSINESS, INTEGRATION
    error_severity VARCHAR(20) NOT NULL, -- LOW, MEDIUM, HIGH, CRITICAL
    error_impact VARCHAR(50), -- USER_EXPERIENCE, SYSTEM_PERFORMANCE, DATA_INTEGRITY, SECURITY
    error_root_cause TEXT, -- Identified root cause
    
    -- Error occurrence tracking
    occurrence_count INTEGER DEFAULT 1,
    first_occurrence TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_occurrence TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Resolution tracking
    resolution_status VARCHAR(20) DEFAULT 'OPEN', -- OPEN, IN_PROGRESS, RESOLVED, IGNORED
    resolution_notes TEXT,
    resolved_by UUID REFERENCES user_master(user_id),
    resolved_at TIMESTAMP WITH TIME ZONE,
    
    -- System context
    service_name VARCHAR(100), -- Microservice name
    service_version VARCHAR(50), -- Service version
    environment VARCHAR(20), -- DEV, STAGING, PROD
    
    -- User impact
    users_affected INTEGER DEFAULT 0,
    sessions_affected INTEGER DEFAULT 0,
    estimated_impact_duration_minutes INTEGER,
    
    -- Technical details
    http_status_code INTEGER,
    http_method VARCHAR(10),
    request_endpoint VARCHAR(500),
    request_size_bytes INTEGER,
    response_size_bytes INTEGER,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create enhanced indexes
CREATE INDEX idx_audit_master_user_id ON audit_master(user_id);
CREATE INDEX idx_audit_master_session_id ON audit_master(session_id);
CREATE INDEX idx_audit_master_activity_type ON audit_master(activity_type);
CREATE INDEX idx_audit_master_activity_category ON audit_master(activity_category);
CREATE INDEX idx_audit_master_entity_type ON audit_master(entity_type);
CREATE INDEX idx_audit_master_created_at ON audit_master(created_at);
CREATE INDEX idx_audit_master_ip_address ON audit_master(ip_address);
CREATE INDEX idx_audit_master_result ON audit_master(result);
CREATE INDEX idx_audit_master_risk_score ON audit_master(risk_score);

-- MEAF-specific indexes
CREATE INDEX idx_audit_master_meaf_path ON audit_master(meaf_entitlement_path);
CREATE INDEX idx_audit_master_meaf_domain ON audit_master(meaf_domain_slug);
CREATE INDEX idx_audit_master_meaf_product ON audit_master(meaf_product_slug);
CREATE INDEX idx_audit_master_meaf_tier ON audit_master(meaf_tier_id);
CREATE INDEX idx_audit_master_meaf_access ON audit_master(meaf_access_granted);

-- Error event indexes
CREATE INDEX idx_audit_master_has_error ON audit_master(has_error);
CREATE INDEX idx_audit_master_error_severity ON audit_master(error_severity);
CREATE INDEX idx_audit_error_events_audit_id ON audit_error_events(audit_id);
CREATE INDEX idx_audit_error_events_type ON audit_error_events(error_type);
CREATE INDEX idx_audit_error_events_category ON audit_error_events(error_category);
CREATE INDEX idx_audit_error_events_severity ON audit_error_events(error_severity);
CREATE INDEX idx_audit_error_events_status ON audit_error_events(resolution_status);

-- JSON attribute indexes
CREATE INDEX idx_audit_master_primary_attributes ON audit_master USING GIN(primary_attributes);
CREATE INDEX idx_audit_master_secondary_attributes ON audit_master USING GIN(secondary_attributes);

-- Create constraint checks
ALTER TABLE audit_master ADD CONSTRAINT chk_activity_type 
    CHECK (activity_type IN (
        'GUEST_VISIT', 'LOGIN', 'REGISTER', 'LOGOUT', 'PASSWORD_CHANGE',
        'TOOL_USAGE', 'CONTENT_VIEW', 'CONTENT_CREATE', 'CONTENT_EDIT', 'CONTENT_DELETE',
        'CONTENT_LIKE', 'CONTENT_COMMENT', 'CONTENT_SHARE', 'CONTENT_DOWNLOAD',
        'TUTORIAL_START', 'TUTORIAL_COMPLETE', 'TUTORIAL_PROGRESS',
        'PRODUCT_PURCHASE', 'PRODUCT_ACCESS', 'PRODUCT_UPGRADE',
        'ACCOUNT_UPDATE', 'PROFILE_CHANGE', 'SETTING_CHANGE',
        'SECURITY_EVENT', 'ERROR_EVENT', 'SYSTEM_EVENT'
    ));

ALTER TABLE audit_master ADD CONSTRAINT chk_activity_category 
    CHECK (activity_category IN ('AUTH', 'TOOLS', 'CONTENT', 'TUTORIALS', 'PRODUCTS', 'ACCOUNT', 'SYSTEM', 'SECURITY'));

ALTER TABLE audit_master ADD CONSTRAINT chk_result 
    CHECK (result IN ('SUCCESS', 'FAILURE', 'PARTIAL', 'ERROR', 'TIMEOUT', 'CANCELLED'));

ALTER TABLE audit_master ADD CONSTRAINT chk_error_severity 
    CHECK (error_severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'));

ALTER TABLE audit_error_events ADD CONSTRAINT chk_error_severity_events 
    CHECK (error_severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'));

ALTER TABLE audit_error_events ADD CONSTRAINT chk_error_category 
    CHECK (error_category IN ('SYSTEM', 'USER', 'SECURITY', 'BUSINESS', 'INTEGRATION'));

ALTER TABLE audit_error_events ADD CONSTRAINT chk_resolution_status 
    CHECK (resolution_status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'IGNORED'));

-- Enhanced views for MEAF integration
CREATE OR REPLACE VIEW audit_meaf_summary AS
SELECT 
    am.activity_type,
    am.activity_category,
    am.meaf_domain_slug,
    am.meaf_product_slug,
    am.meaf_tier_name,
    COUNT(*) as total_activities,
    COUNT(DISTINCT am.user_id) as unique_users,
    COUNT(DISTINCT am.session_id) as unique_sessions,
    COUNT(CASE WHEN am.meaf_access_granted = TRUE THEN 1 END) as access_granted,
    COUNT(CASE WHEN am.has_error = TRUE THEN 1 END) as error_activities,
    AVG(am.duration_ms) as avg_duration_ms,
    AVG(am.risk_score) as avg_risk_score,
    DATE(am.created_at) as activity_date
FROM audit_master am
GROUP BY am.activity_type, am.activity_category, am.meaf_domain_slug, 
         am.meaf_product_slug, am.meaf_tier_name, DATE(am.created_at);

CREATE OR REPLACE VIEW audit_error_summary AS
SELECT 
    aee.error_category,
    aee.error_severity,
    aee.error_type,
    COUNT(*) as error_count,
    COUNT(DISTINCT am.user_id) as affected_users,
    COUNT(DISTINCT am.session_id) as affected_sessions,
    AVG(aee.occurrence_count) as avg_occurrences,
    COUNT(CASE WHEN aee.resolution_status = 'RESOLVED' THEN 1 END) as resolved_errors,
    DATE(am.created_at) as error_date
FROM audit_error_events aee
JOIN audit_master am ON aee.audit_id = am.audit_id
GROUP BY aee.error_category, aee.error_severity, aee.error_type, DATE(am.created_at);

-- Functions for MEAF-enhanced audit operations
CREATE OR REPLACE FUNCTION create_audit_record_with_meaf(
    p_user_id UUID,
    p_session_id VARCHAR,
    p_activity_type VARCHAR,
    p_activity_category VARCHAR,
    p_action VARCHAR,
    p_description TEXT,
    p_result VARCHAR,
    p_meaf_path TEXT,
    p_meaf_tier_id INTEGER,
    p_meaf_access_granted BOOLEAN,
    p_ip_address VARCHAR,
    p_user_agent TEXT,
    p_duration_ms INTEGER,
    p_risk_score INTEGER DEFAULT 0
) RETURNS UUID AS $$
DECLARE
    v_audit_id UUID;
    v_meaf_domain VARCHAR(50);
    v_meaf_product VARCHAR(50);
    v_meaf_subproduct VARCHAR(50);
    v_meaf_screen VARCHAR(50);
    v_meaf_layout VARCHAR(50);
    v_meaf_feature VARCHAR(50);
    v_meaf_function VARCHAR(50);
    v_meaf_attribute VARCHAR(50);
    v_meaf_tier_name VARCHAR(20);
BEGIN
    -- Parse MEAF path components
    IF p_meaf_path IS NOT NULL THEN
        SELECT 
            split_part(p_meaf_path, '.', 1),
            split_part(p_meaf_path, '.', 2),
            split_part(p_meaf_path, '.', 3),
            split_part(p_meaf_path, '.', 4),
            split_part(p_meaf_path, '.', 5),
            split_part(p_meaf_path, '.', 6),
            split_part(p_meaf_path, '.', 7),
            split_part(p_meaf_path, '.', 8)
        INTO v_meaf_domain, v_meaf_product, v_meaf_subproduct, v_meaf_screen,
             v_meaf_layout, v_meaf_feature, v_meaf_function, v_meaf_attribute;
    END IF;
    
    -- Get tier name
    SELECT tier_name INTO v_meaf_tier_name
    FROM tier_master 
    WHERE tier_id = p_meaf_tier_id;
    
    -- Create audit record
    INSERT INTO audit_master (
        user_id, session_id, activity_type, activity_category, action,
        description, result, meaf_entitlement_path, meaf_domain_slug,
        meaf_product_slug, meaf_subproduct_slug, meaf_screen_slug,
        meaf_layout_slug, meaf_feature_slug, meaf_function_slug,
        meaf_attribute_slug, meaf_tier_id, meaf_tier_name,
        meaf_access_granted, ip_address, user_agent, duration_ms,
        risk_score, has_error
    ) VALUES (
        p_user_id, p_session_id, p_activity_type, p_activity_category, p_action,
        p_description, p_result, p_meaf_path, v_meaf_domain,
        v_meaf_product, v_meaf_subproduct, v_meaf_screen,
        v_meaf_layout, v_meaf_feature, v_meaf_function,
        v_meaf_attribute, p_meaf_tier_id, v_meaf_tier_name,
        p_meaf_access_granted, p_ip_address, p_user_agent, p_duration_ms,
        p_risk_score, FALSE
    ) RETURNING audit_id INTO v_audit_id;
    
    RETURN v_audit_id;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION bind_error_to_audit(
    p_audit_id UUID,
    p_error_type VARCHAR,
    p_error_message TEXT,
    p_error_category VARCHAR,
    p_error_severity VARCHAR,
    p_stack_trace TEXT,
    p_error_context JSONB
) RETURNS UUID AS $$
DECLARE
    v_error_id UUID;
BEGIN
    -- Create error event
    INSERT INTO audit_error_events (
        audit_id, error_type, error_message, error_category,
        error_severity, error_stack_trace, error_context
    ) VALUES (
        p_audit_id, p_error_type, p_error_message, p_error_category,
        p_error_severity, p_stack_trace, p_error_context
    ) RETURNING error_id INTO v_error_id;
    
    -- Update audit record to indicate error binding
    UPDATE audit_master 
    SET 
        has_error = TRUE,
        error_event_id = v_error_id,
        error_severity = p_error_severity,
        error_category = p_error_category,
        error_count = 1,
        result = CASE WHEN result = 'SUCCESS' THEN 'ERROR' ELSE result END
    WHERE audit_id = p_audit_id;
    
    RETURN v_error_id;
END;
$$ LANGUAGE plpgsql;

-- Triggers for updated_at timestamps
CREATE TRIGGER update_audit_master_updated_at 
    BEFORE UPDATE ON audit_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_audit_error_events_updated_at 
    BEFORE UPDATE ON audit_error_events 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
