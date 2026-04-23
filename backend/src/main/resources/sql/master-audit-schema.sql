-- Master Audit Schema for Comprehensive Activity Logging
-- Tracks all user activities: guest visits, logins, registrations, tool usage, content interactions

-- Enhanced audit_master table for comprehensive logging
DROP TABLE IF EXISTS audit_master CASCADE;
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
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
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
    
    -- Foreign key constraints
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE SET NULL
);

-- Create specialized indexes for performance
CREATE INDEX idx_audit_master_user_id ON audit_master(user_id);
CREATE INDEX idx_audit_master_session_id ON audit_master(session_id);
CREATE INDEX idx_audit_master_activity_type ON audit_master(activity_type);
CREATE INDEX idx_audit_master_activity_category ON audit_master(activity_category);
CREATE INDEX idx_audit_master_entity_type ON audit_master(entity_type);
CREATE INDEX idx_audit_master_created_at ON audit_master(created_at);
CREATE INDEX idx_audit_master_ip_address ON audit_master(ip_address);
CREATE INDEX idx_audit_master_result ON audit_master(result);
CREATE INDEX idx_audit_master_risk_score ON audit_master(risk_score);
CREATE INDEX idx_audit_master_primary_attributes ON audit_master USING GIN(primary_attributes);
CREATE INDEX idx_audit_master_secondary_attributes ON audit_master USING GIN(secondary_attributes);

-- Create partitioned table for high-volume data (optional for future scaling)
-- This would be implemented if audit volume becomes very high

-- Activity type definitions and constraints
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

-- Create audit summary tables for reporting
CREATE TABLE audit_daily_summary (
    summary_date DATE PRIMARY KEY,
    total_activities BIGINT,
    unique_users BIGINT,
    unique_guests BIGINT,
    tool_usage_count BIGINT,
    content_views BIGINT,
    content_creations BIGINT,
    logins BIGINT,
    registrations BIGINT,
    errors BIGINT,
    avg_response_time_ms NUMERIC(10,2),
    avg_risk_score NUMERIC(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_hourly_summary (
    summary_hour TIMESTAMP PRIMARY KEY,
    activity_type VARCHAR(50),
    activity_count BIGINT,
    unique_users BIGINT,
    avg_response_time_ms NUMERIC(10,2),
    error_rate NUMERIC(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for summary tables
CREATE INDEX idx_audit_daily_summary_date ON audit_daily_summary(summary_date);
CREATE INDEX idx_audit_hourly_summary_hour ON audit_hourly_summary(summary_hour);
CREATE INDEX idx_audit_hourly_summary_type ON audit_hourly_summary(activity_type);

-- Create audit retention policy function
CREATE OR REPLACE FUNCTION cleanup_old_audit_logs()
RETURNS void AS $$
BEGIN
    -- Delete logs older than 2 years
    DELETE FROM audit_master 
    WHERE created_at < CURRENT_DATE - INTERVAL '2 years';
    
    -- Delete daily summaries older than 5 years
    DELETE FROM audit_daily_summary 
    WHERE summary_date < CURRENT_DATE - INTERVAL '5 years';
    
    -- Delete hourly summaries older than 1 year
    DELETE FROM audit_hourly_summary 
    WHERE summary_hour < CURRENT_TIMESTAMP - INTERVAL '1 year';
END;
$$ LANGUAGE plpgsql;

-- Create trigger for automatic cleanup (run weekly)
-- This would be implemented as a scheduled job in production

-- Create view for common audit queries
CREATE VIEW audit_activity_summary AS
SELECT 
    activity_type,
    activity_category,
    COUNT(*) as activity_count,
    COUNT(DISTINCT user_id) as unique_users,
    COUNT(DISTINCT session_id) as unique_sessions,
    AVG(duration_ms) as avg_duration_ms,
    AVG(risk_score) as avg_risk_score,
    COUNT(CASE WHEN result = 'SUCCESS' THEN 1 END) as success_count,
    COUNT(CASE WHEN result = 'FAILURE' THEN 1 END) as failure_count,
    DATE(created_at) as activity_date
FROM audit_master
GROUP BY activity_type, activity_category, DATE(created_at);

-- Create materialized view for real-time dashboard (refresh every 5 minutes)
CREATE MATERIALIZED VIEW audit_realtime_stats AS
SELECT 
    'TOTAL_ACTIVITIES' as metric_name,
    COUNT(*) as metric_value,
    CURRENT_TIMESTAMP as last_updated
FROM audit_master
WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours'

UNION ALL

SELECT 
    'ACTIVE_USERS' as metric_name,
    COUNT(DISTINCT user_id) as metric_value,
    CURRENT_TIMESTAMP as last_updated
FROM audit_master
WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours' AND user_id IS NOT NULL

UNION ALL

SELECT 
    'GUEST_SESSIONS' as metric_name,
    COUNT(DISTINCT session_id) as metric_value,
    CURRENT_TIMESTAMP as last_updated
FROM audit_master
WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours' AND user_id IS NULL

UNION ALL

SELECT 
    'TOOL_USAGE' as metric_name,
    COUNT(*) as metric_value,
    CURRENT_TIMESTAMP as last_updated
FROM audit_master
WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours' AND activity_category = 'TOOLS'

UNION ALL

SELECT 
    'ERROR_RATE' as metric_name,
    ROUND(
        (COUNT(CASE WHEN result = 'ERROR' THEN 1 END) * 100.0 / COUNT(*)), 2
    ) as metric_value,
    CURRENT_TIMESTAMP as last_updated
FROM audit_master
WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours';

-- Create unique index for materialized view refresh
CREATE UNIQUE INDEX idx_audit_realtime_stats_metric ON audit_realtime_stats(metric_name);

-- Function to refresh materialized view
CREATE OR REPLACE FUNCTION refresh_audit_stats()
RETURNS void AS $$
BEGIN
    REFRESH MATERIALIZED VIEW CONCURRENTLY audit_realtime_stats;
END;
$$ LANGUAGE plpgsql;

-- Grant permissions (adjust as needed for your security model)
-- GRANT SELECT ON audit_master TO analytics_role;
-- GRANT SELECT ON audit_activity_summary TO analytics_role;
-- GRANT SELECT ON audit_realtime_stats TO analytics_role;
