-- Cookie Management and Usage Tracking Schema
-- Comprehensive cookie tracking, consent management, and privacy compliance

-- Cookie Master - Cookie definitions and configurations
CREATE TABLE IF NOT EXISTS cookie_master (
    cookie_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cookie_name VARCHAR(100) NOT NULL UNIQUE,
    cookie_category VARCHAR(50) NOT NULL, -- 'ESSENTIAL', 'ANALYTICAL', 'MARKETING', 'FUNCTIONAL', 'SOCIAL'
    cookie_type VARCHAR(20) NOT NULL, -- 'SESSION', 'PERSISTENT', 'SECURE', 'HTTP_ONLY'
    domain VARCHAR(255) NOT NULL,
    path VARCHAR(255) DEFAULT '/',
    max_age_seconds INTEGER,
    expires_after_days INTEGER,
    same_site VARCHAR(20) DEFAULT 'LAX', -- 'STRICT', 'LAX', 'NONE'
    secure_flag BOOLEAN DEFAULT FALSE,
    http_only_flag BOOLEAN DEFAULT FALSE,
    description TEXT,
    purpose TEXT NOT NULL,
    data_retention_days INTEGER,
    third_party BOOLEAN DEFAULT FALSE,
    third_party_domain VARCHAR(255),
    gdpr_compliant BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Cookie Consent Records - User consent tracking
CREATE TABLE IF NOT EXISTS cookie_consent_record (
    consent_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES user_master(user_id) ON DELETE CASCADE,
    session_id VARCHAR(255), -- For guest users
    consent_version VARCHAR(20) NOT NULL DEFAULT '1.0',
    consent_status VARCHAR(20) NOT NULL, -- 'ACCEPTED', 'REJECTED', 'PARTIAL', 'WITHDRAWN'
    consent_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent TEXT,
    consent_method VARCHAR(50), -- 'BANNER', 'SETTINGS', 'API', 'IMPLICIT'
    gdpr_basis VARCHAR(50), -- 'CONSENT', 'LEGITIMATE_INTEREST', 'CONTRACTUAL'
    withdrawal_reason TEXT,
    legal_notice_version VARCHAR(20),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Cookie Consent Details - Category-level consent
CREATE TABLE IF NOT EXISTS cookie_consent_detail (
    detail_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    consent_id UUID NOT NULL REFERENCES cookie_consent_record(consent_id) ON DELETE CASCADE,
    cookie_category VARCHAR(50) NOT NULL,
    is_allowed BOOLEAN NOT NULL,
    consent_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(consent_id, cookie_category)
);

-- Cookie Usage Events - Real-time cookie usage tracking
CREATE TABLE IF NOT EXISTS cookie_usage_event (
    usage_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cookie_id UUID NOT NULL REFERENCES cookie_master(cookie_id) ON DELETE CASCADE,
    user_id UUID REFERENCES user_master(user_id) ON DELETE SET NULL,
    session_id VARCHAR(255),
    event_type VARCHAR(50) NOT NULL, -- 'CREATED', 'READ', 'UPDATED', 'DELETED', 'EXPIRED'
    event_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent TEXT,
    referrer VARCHAR(500),
    cookie_value_hash VARCHAR(64), -- Hash of cookie value for privacy
    cookie_size_bytes INTEGER,
    domain_used VARCHAR(255),
    path_used VARCHAR(255),
    consent_verified BOOLEAN DEFAULT FALSE,
    gdpr_compliant BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Cookie Analytics - Aggregated cookie usage statistics
CREATE TABLE IF NOT EXISTS cookie_analytics (
    analytics_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    date DATE NOT NULL,
    cookie_id UUID NOT NULL REFERENCES cookie_master(cookie_id) ON DELETE CASCADE,
    cookie_category VARCHAR(50) NOT NULL,
    total_events BIGINT DEFAULT 0,
    unique_users BIGINT DEFAULT 0,
    unique_sessions BIGINT DEFAULT 0,
    consent_accepted_events BIGINT DEFAULT 0,
    consent_rejected_events BIGINT DEFAULT 0,
    avg_cookie_size_bytes NUMERIC(10,2),
    consent_rate NUMERIC(5,2), -- Percentage of events with valid consent
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(date, cookie_id)
);

-- Cookie Preferences - User cookie preferences
CREATE TABLE IF NOT EXISTS cookie_preferences (
    preference_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES user_master(user_id) ON DELETE CASCADE,
    session_id VARCHAR(255), -- For guest users
    essential_cookies BOOLEAN DEFAULT TRUE, -- Cannot be disabled
    analytics_cookies BOOLEAN DEFAULT FALSE,
    marketing_cookies BOOLEAN DEFAULT FALSE,
    functional_cookies BOOLEAN DEFAULT FALSE,
    social_cookies BOOLEAN DEFAULT FALSE,
    preference_source VARCHAR(50), -- 'USER_CHOICE', 'DEFAULT', 'GEO_LOCATION'
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE, -- When preferences expire
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Cookie Compliance Logs - GDPR/CCPA compliance tracking
CREATE TABLE IF NOT EXISTS cookie_compliance_log (
    log_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES user_master(user_id) ON DELETE SET NULL,
    session_id VARCHAR(255),
    compliance_event VARCHAR(50) NOT NULL, -- 'CONSENT_REQUESTED', 'CONSENT_GIVEN', 'CONSENT_WITHDRAWN', 'DATA_EXPORT', 'DATA_DELETE'
    compliance_type VARCHAR(20) NOT NULL, -- 'GDPR', 'CCPA', 'LGPD', 'PIPEDA'
    event_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent TEXT,
    request_details JSONB,
    response_details JSONB,
    processing_time_ms INTEGER,
    automated BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_cookie_master_name ON cookie_master(cookie_name);
CREATE INDEX IF NOT EXISTS idx_cookie_master_category ON cookie_master(cookie_category);
CREATE INDEX IF NOT EXISTS idx_cookie_master_domain ON cookie_master(domain);
CREATE INDEX IF NOT EXISTS idx_cookie_consent_record_user_id ON cookie_consent_record(user_id);
CREATE INDEX IF NOT EXISTS idx_cookie_consent_record_session_id ON cookie_consent_record(session_id);
CREATE INDEX IF NOT EXISTS idx_cookie_consent_record_timestamp ON cookie_consent_record(consent_timestamp);
CREATE INDEX IF NOT EXISTS idx_cookie_consent_detail_consent_id ON cookie_consent_detail(consent_id);
CREATE INDEX IF NOT EXISTS idx_cookie_consent_detail_category ON cookie_consent_detail(cookie_category);
CREATE INDEX IF NOT EXISTS idx_cookie_usage_event_cookie_id ON cookie_usage_event(cookie_id);
CREATE INDEX IF NOT EXISTS idx_cookie_usage_event_user_id ON cookie_usage_event(user_id);
CREATE INDEX IF NOT EXISTS idx_cookie_usage_event_session_id ON cookie_usage_event(session_id);
CREATE INDEX IF NOT EXISTS idx_cookie_usage_event_timestamp ON cookie_usage_event(event_timestamp);
CREATE INDEX IF NOT EXISTS idx_cookie_usage_event_type ON cookie_usage_event(event_type);
CREATE INDEX IF NOT EXISTS idx_cookie_analytics_date ON cookie_analytics(date);
CREATE INDEX IF NOT EXISTS idx_cookie_analytics_cookie_id ON cookie_analytics(cookie_id);
CREATE INDEX IF NOT EXISTS idx_cookie_preferences_user_id ON cookie_preferences(user_id);
CREATE INDEX IF NOT EXISTS idx_cookie_preferences_session_id ON cookie_preferences(session_id);
CREATE INDEX IF NOT EXISTS idx_cookie_compliance_log_user_id ON cookie_compliance_log(user_id);
CREATE INDEX IF NOT EXISTS idx_cookie_compliance_log_timestamp ON cookie_compliance_log(event_timestamp);

-- Create views for common queries
CREATE OR REPLACE VIEW cookie_usage_summary AS
SELECT 
    cm.cookie_name,
    cm.cookie_category,
    cm.cookie_type,
    COUNT(cue.usage_id) as total_usage,
    COUNT(DISTINCT cue.user_id) as unique_users,
    COUNT(DISTINCT cue.session_id) as unique_sessions,
    COUNT(CASE WHEN cue.consent_verified = TRUE THEN 1 END) as consent_verified_usage,
    AVG(cue.cookie_size_bytes) as avg_cookie_size,
    MAX(cue.event_timestamp) as last_usage
FROM cookie_master cm
LEFT JOIN cookie_usage_event cue ON cm.cookie_id = cue.cookie_id
GROUP BY cm.cookie_id, cm.cookie_name, cm.cookie_category, cm.cookie_type;

CREATE OR REPLACE VIEW user_consent_status AS
SELECT 
    um.user_id,
    um.email,
    COALESCE(ccr.consent_status, 'NONE') as latest_consent_status,
    COALESCE(ccr.consent_timestamp, NULL) as consent_timestamp,
    cp.essential_cookies,
    cp.analytics_cookies,
    cp.marketing_cookies,
    cp.functional_cookies,
    cp.social_cookies,
    cp.last_updated as preferences_updated
FROM user_master um
LEFT JOIN (
    SELECT DISTINCT ON (user_id) user_id, consent_status, consent_timestamp
    FROM cookie_consent_record 
    ORDER BY user_id, consent_timestamp DESC
) ccr ON um.user_id = ccr.user_id
LEFT JOIN cookie_preferences cp ON um.user_id = cp.user_id;

-- Functions for cookie management
CREATE OR REPLACE FUNCTION check_cookie_consent(
    p_user_id UUID,
    p_session_id VARCHAR,
    p_cookie_category VARCHAR
) RETURNS BOOLEAN AS $$
DECLARE
    v_consent_allowed BOOLEAN := FALSE;
    v_consent_status VARCHAR(20);
BEGIN
    -- Check user consent first
    SELECT is_allowed INTO v_consent_allowed
    FROM cookie_consent_detail ccd
    JOIN cookie_consent_record ccr ON ccd.consent_id = ccr.consent_id
    WHERE ccr.user_id = p_user_id 
    AND ccd.cookie_category = p_cookie_category
    AND ccr.consent_status = 'ACCEPTED'
    ORDER BY ccr.consent_timestamp DESC
    LIMIT 1;
    
    -- If no user consent, check session consent
    IF v_consent_allowed IS NULL THEN
        SELECT is_allowed INTO v_consent_allowed
        FROM cookie_consent_detail ccd
        JOIN cookie_consent_record ccr ON ccd.consent_id = ccr.consent_id
        WHERE ccr.session_id = p_session_id 
        AND ccd.cookie_category = p_cookie_category
        AND ccr.consent_status = 'ACCEPTED'
        ORDER BY ccr.consent_timestamp DESC
        LIMIT 1;
    END IF;
    
    -- Essential cookies are always allowed
    IF p_cookie_category = 'ESSENTIAL' THEN
        v_consent_allowed := TRUE;
    END IF;
    
    RETURN COALESCE(v_consent_allowed, FALSE);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION log_cookie_usage(
    p_cookie_id UUID,
    p_user_id UUID,
    p_session_id VARCHAR,
    p_event_type VARCHAR,
    p_ip_address VARCHAR,
    p_user_agent TEXT,
    p_cookie_value_hash VARCHAR,
    p_cookie_size_bytes INTEGER
) RETURNS UUID AS $$
DECLARE
    v_usage_id UUID;
    v_consent_verified BOOLEAN := FALSE;
BEGIN
    -- Verify consent for this cookie
    SELECT cm.cookie_category INTO v_consent_verified
    FROM cookie_master cm
    WHERE cm.cookie_id = p_cookie_id;
    
    IF v_consent_verified IS NOT NULL THEN
        v_consent_verified := check_cookie_consent(p_user_id, p_session_id, v_consent_verified);
    END IF;
    
    -- Create usage record
    INSERT INTO cookie_usage_event (
        cookie_id, user_id, session_id, event_type, 
        ip_address, user_agent, cookie_value_hash, 
        cookie_size_bytes, consent_verified
    ) VALUES (
        p_cookie_id, p_user_id, p_session_id, p_event_type,
        p_ip_address, p_user_agent, p_cookie_value_hash,
        p_cookie_size_bytes, v_consent_verified
    ) RETURNING usage_id INTO v_usage_id;
    
    -- Update analytics
    INSERT INTO cookie_analytics (
        date, cookie_id, cookie_category, total_events, 
        unique_users, consent_accepted_events
    ) VALUES (
        CURRENT_DATE, p_cookie_id, 
        (SELECT cookie_category FROM cookie_master WHERE cookie_id = p_cookie_id),
        1, 
        CASE WHEN p_user_id IS NOT NULL THEN 1 ELSE 0 END,
        CASE WHEN v_consent_verified = TRUE THEN 1 ELSE 0 END
    ) ON CONFLICT (date, cookie_id) 
    DO UPDATE SET 
        total_events = cookie_analytics.total_events + 1,
        unique_users = cookie_analytics.unique_users + CASE WHEN p_user_id IS NOT NULL THEN 1 ELSE 0 END,
        consent_accepted_events = cookie_analytics.consent_accepted_events + CASE WHEN v_consent_verified = TRUE THEN 1 ELSE 0 END,
        updated_at = CURRENT_TIMESTAMP;
    
    RETURN v_usage_id;
END;
$$ LANGUAGE plpgsql;

-- Trigger for updated_at timestamps
CREATE TRIGGER update_cookie_master_updated_at 
    BEFORE UPDATE ON cookie_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_cookie_consent_record_updated_at 
    BEFORE UPDATE ON cookie_consent_record 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_cookie_preferences_updated_at 
    BEFORE UPDATE ON cookie_preferences 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_cookie_analytics_updated_at 
    BEFORE UPDATE ON cookie_analytics 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
