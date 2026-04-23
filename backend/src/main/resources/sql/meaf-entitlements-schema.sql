-- MEAF Entitlement Mapping and Policy Engine Schema
-- Defines user tiers, entitlement configurations, and access control

-- User Tiers (GUEST, FREE, PRO, PREMIUM)
CREATE TABLE IF NOT EXISTS tier_master (
    tier_id INTEGER PRIMARY KEY,
    tier_name VARCHAR(20) UNIQUE NOT NULL, -- 'GUEST', 'FREE', 'PRO', 'PREMIUM'
    display_name VARCHAR(50) NOT NULL,
    description TEXT,
    max_api_calls_per_hour INTEGER DEFAULT 100,
    max_file_upload_mb INTEGER DEFAULT 10,
    max_concurrent_sessions INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Entitlement Mapping (The Policy Engine)
CREATE TABLE IF NOT EXISTS tier_entitlement_config (
    id SERIAL PRIMARY KEY,
    tier_id INTEGER NOT NULL REFERENCES tier_master(tier_id) ON DELETE CASCADE,
    entitlement_type VARCHAR(20) NOT NULL, -- 'DOMAIN', 'PRODUCT', 'SUBPRODUCT', 'SCREEN', 'LAYOUT', 'FEATURE', 'FUNCTION', 'ATTRIBUTE'
    entitlement_ref_id UUID NOT NULL, -- Points to the relevant Master ID
    is_enabled BOOLEAN DEFAULT TRUE,
    attribute_value JSONB, -- Override value for this tier
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(tier_id, entitlement_type, entitlement_ref_id)
);

-- User Entitlement Cache (For performance)
CREATE TABLE IF NOT EXISTS user_entitlement_cache (
    cache_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    tier_id INTEGER NOT NULL REFERENCES tier_master(tier_id),
    entitlement_path TEXT NOT NULL, -- Full path: tools.hash.sha256.execute
    is_allowed BOOLEAN NOT NULL,
    attribute_value JSONB,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, entitlement_path)
);

-- Role-Based Access Control
CREATE TABLE IF NOT EXISTS role_master (
    role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    role_type VARCHAR(20) DEFAULT 'USER', -- 'USER', 'ADMIN', 'SYSTEM'
    level INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    is_system_role BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- User Role Assignments
CREATE TABLE IF NOT EXISTS user_role (
    user_role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES role_master(role_id) ON DELETE CASCADE,
    assigned_by UUID REFERENCES user_master(user_id),
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(user_id, role_id)
);

-- Role Entitlement Overrides
CREATE TABLE IF NOT EXISTS role_entitlement_override (
    override_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id UUID NOT NULL REFERENCES role_master(role_id) ON DELETE CASCADE,
    entitlement_path TEXT NOT NULL,
    is_allowed BOOLEAN NOT NULL,
    attribute_value JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_id, entitlement_path)
);

-- Feature Flags (Dynamic feature control)
CREATE TABLE IF NOT EXISTS feature_flag (
    flag_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_enabled BOOLEAN DEFAULT FALSE,
    rollout_percentage INTEGER DEFAULT 0, -- 0-100
    target_tiers INTEGER[], -- Array of tier IDs
    target_roles UUID[], -- Array of role IDs
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- User Feature Flag Assignments
CREATE TABLE IF NOT EXISTS user_feature_flag (
    assignment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    flag_id UUID NOT NULL REFERENCES feature_flag(flag_id) ON DELETE CASCADE,
    is_enabled BOOLEAN NOT NULL,
    assigned_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, flag_id)
);

-- API Rate Limiting
CREATE TABLE IF NOT EXISTS api_rate_limit (
    limit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES user_master(user_id) ON DELETE CASCADE,
    tier_id INTEGER REFERENCES tier_master(tier_id),
    api_endpoint VARCHAR(255) NOT NULL,
    request_count INTEGER DEFAULT 0,
    window_start TIMESTAMP WITH TIME ZONE NOT NULL,
    window_end TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Quota Tracking
CREATE TABLE IF NOT EXISTS user_quota (
    quota_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_master(user_id) ON DELETE CASCADE,
    tier_id INTEGER NOT NULL REFERENCES tier_master(tier_id),
    quota_type VARCHAR(50) NOT NULL, -- 'API_CALLS', 'FILE_UPLOAD', 'STORAGE', 'BANDWIDTH'
    current_usage INTEGER DEFAULT 0,
    max_limit INTEGER NOT NULL,
    reset_date TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, quota_type)
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_tier_entitlement_config_tier_id ON tier_entitlement_config(tier_id);
CREATE INDEX IF NOT EXISTS idx_tier_entitlement_config_type ON tier_entitlement_config(entitlement_type);
CREATE INDEX IF NOT EXISTS idx_tier_entitlement_config_ref_id ON tier_entitlement_config(entitlement_ref_id);
CREATE INDEX IF NOT EXISTS idx_user_entitlement_cache_user_id ON user_entitlement_cache(user_id);
CREATE INDEX IF NOT EXISTS idx_user_entitlement_cache_path ON user_entitlement_cache(entitlement_path);
CREATE INDEX IF NOT EXISTS idx_user_entitlement_cache_expires ON user_entitlement_cache(expires_at);
CREATE INDEX IF NOT EXISTS idx_role_master_slug ON role_master(slug);
CREATE INDEX IF NOT EXISTS idx_role_master_type ON role_master(role_type);
CREATE INDEX IF NOT EXISTS idx_user_role_user_id ON user_role(user_id);
CREATE INDEX IF NOT EXISTS idx_user_role_role_id ON user_role(role_id);
CREATE INDEX IF NOT EXISTS idx_role_entitlement_override_role_id ON role_entitlement_override(role_id);
CREATE INDEX IF NOT EXISTS idx_role_entitlement_override_path ON role_entitlement_override(entitlement_path);
CREATE INDEX IF NOT EXISTS idx_feature_flag_slug ON feature_flag(slug);
CREATE INDEX IF NOT EXISTS idx_feature_flag_enabled ON feature_flag(is_enabled);
CREATE INDEX IF NOT EXISTS idx_user_feature_flag_user_id ON user_feature_flag(user_id);
CREATE INDEX IF NOT EXISTS idx_api_rate_limit_user_id ON api_rate_limit(user_id);
CREATE INDEX IF NOT EXISTS idx_api_rate_limit_endpoint ON api_rate_limit(api_endpoint);
CREATE INDEX IF NOT EXISTS idx_api_rate_limit_window ON api_rate_limit(window_start, window_end);
CREATE INDEX IF NOT EXISTS idx_user_quota_user_id ON user_quota(user_id);
CREATE INDEX IF NOT EXISTS idx_user_quota_type ON user_quota(quota_type);

-- Create view for user entitlement summary
CREATE OR REPLACE VIEW user_entitlement_summary AS
SELECT 
    um.user_id,
    um.email,
    tm.tier_id,
    tm.tier_name,
    tm.display_name,
    COUNT(DISTINCT tec.entitlement_ref_id) as total_entitlements,
    COUNT(DISTINCT CASE WHEN tec.is_enabled THEN tec.entitlement_ref_id END) as enabled_entitlements,
    COUNT(DISTINCT ur.role_id) as role_count,
    CURRENT_TIMESTAMP as calculated_at
FROM user_master um
LEFT JOIN tier_master tm ON um.current_tier_id = tm.tier_id
LEFT JOIN tier_entitlement_config tec ON tm.tier_id = tec.tier_id
LEFT JOIN user_role ur ON um.user_id = ur.user_id AND ur.is_active = TRUE
GROUP BY um.user_id, um.email, tm.tier_id, tm.tier_name, tm.display_name;

-- Create view for entitlement path resolution
CREATE OR REPLACE VIEW entitlement_path_view AS
SELECT 
    tec.tier_id,
    tm.tier_name,
    tec.entitlement_type,
    tec.entitlement_ref_id,
    tec.is_enabled,
    tec.attribute_value,
    -- Build the full path based on entitlement type
    CASE tec.entitlement_type
        WHEN 'DOMAIN' THEN (SELECT slug FROM domain_master WHERE domain_id = tec.entitlement_ref_id)
        WHEN 'PRODUCT' THEN (SELECT dm.slug || '.' || pm.slug 
                             FROM product_master pm 
                             JOIN domain_master dm ON pm.domain_id = dm.domain_id 
                             WHERE pm.product_id = tec.entitlement_ref_id)
        WHEN 'SUBPRODUCT' THEN (SELECT dm.slug || '.' || pm.slug || '.' || spm.slug 
                                 FROM subproduct_master spm 
                                 JOIN product_master pm ON spm.product_id = pm.product_id 
                                 JOIN domain_master dm ON pm.domain_id = dm.domain_id 
                                 WHERE spm.subproduct_id = tec.entitlement_ref_id)
        WHEN 'FUNCTION' THEN (SELECT dm.slug || '.' || pm.slug || '.' || spm.slug || '.' || sm.slug || '.' || lm.slug || '.' || fm.slug || '.' || fum.slug 
                               FROM function_master fum 
                               JOIN feature_master fm ON fum.feature_id = fm.feature_id 
                               JOIN layout_master lm ON fm.layout_id = lm.layout_id 
                               JOIN screen_master sm ON lm.screen_id = sm.screen_id 
                               JOIN subproduct_master spm ON sm.subproduct_id = spm.subproduct_id 
                               JOIN product_master pm ON spm.product_id = pm.product_id 
                               JOIN domain_master dm ON pm.domain_id = dm.domain_id 
                               WHERE fum.function_id = tec.entitlement_ref_id)
        ELSE 'UNKNOWN_PATH'
    END as entitlement_path
FROM tier_entitlement_config tec
JOIN tier_master tm ON tec.tier_id = tm.tier_id;

-- Function to check user entitlement
CREATE OR REPLACE FUNCTION check_user_entitlement(
    p_user_id UUID,
    p_entitlement_path TEXT
) RETURNS BOOLEAN AS $$
DECLARE
    v_is_allowed BOOLEAN := FALSE;
    v_tier_id INTEGER;
    v_cache_expires TIMESTAMP WITH TIME ZONE;
BEGIN
    -- Get user's tier
    SELECT current_tier_id INTO v_tier_id 
    FROM user_master 
    WHERE user_id = p_user_id;
    
    IF v_tier_id IS NULL THEN
        RETURN FALSE;
    END IF;
    
    -- Check cache first
    SELECT is_allowed, expires_at INTO v_is_allowed, v_cache_expires
    FROM user_entitlement_cache 
    WHERE user_id = p_user_id AND entitlement_path = p_entitlement_path AND expires_at > CURRENT_TIMESTAMP;
    
    IF v_is_allowed IS NOT NULL THEN
        RETURN v_is_allowed;
    END IF;
    
    -- Check tier entitlements
    SELECT is_allowed INTO v_is_allowed
    FROM entitlement_path_view 
    WHERE tier_id = v_tier_id AND entitlement_path = p_entitlement_path AND is_enabled = TRUE;
    
    IF v_is_allowed IS NULL THEN
        v_is_allowed := FALSE;
    END IF;
    
    -- Cache the result for 1 hour
    INSERT INTO user_entitlement_cache (user_id, tier_id, entitlement_path, is_allowed, expires_at)
    VALUES (p_user_id, v_tier_id, p_entitlement_path, v_is_allowed, CURRENT_TIMESTAMP + INTERVAL '1 hour')
    ON CONFLICT (user_id, entitlement_path) 
    DO UPDATE SET 
        is_allowed = EXCLUDED.is_allowed,
        expires_at = CURRENT_TIMESTAMP + INTERVAL '1 hour';
    
    RETURN v_is_allowed;
END;
$$ LANGUAGE plpgsql;

-- Function to get user attribute value
CREATE OR REPLACE FUNCTION get_user_attribute(
    p_user_id UUID,
    p_attribute_path TEXT
) RETURNS JSONB AS $$
DECLARE
    v_attribute_value JSONB;
    v_tier_id INTEGER;
BEGIN
    -- Get user's tier
    SELECT current_tier_id INTO v_tier_id 
    FROM user_master 
    WHERE user_id = p_user_id;
    
    IF v_tier_id IS NULL THEN
        RETURN NULL;
    END IF;
    
    -- Get tier-specific attribute value
    SELECT attribute_value INTO v_attribute_value
    FROM tier_entitlement_config tec
    JOIN tier_master tm ON tec.tier_id = tm.tier_id
    JOIN attribute_master am ON tec.entitlement_ref_id = am.attribute_id
    JOIN function_master fum ON am.function_id = fum.function_id
    JOIN feature_master fm ON fum.feature_id = fm.feature_id
    JOIN layout_master lm ON fm.layout_id = lm.layout_id
    JOIN screen_master sm ON lm.screen_id = sm.screen_id
    JOIN subproduct_master spm ON sm.subproduct_id = spm.subproduct_id
    JOIN product_master pm ON spm.product_id = pm.product_id
    JOIN domain_master dm ON pm.domain_id = dm.domain_id
    WHERE tec.tier_id = v_tier_id 
    AND tec.entitlement_type = 'ATTRIBUTE'
    AND dm.slug || '.' || pm.slug || '.' || spm.slug || '.' || sm.slug || '.' || lm.slug || '.' || fm.slug || '.' || fum.slug || '.' || am.slug = p_attribute_path
    AND tec.is_enabled = TRUE;
    
    -- If no tier-specific value, return default
    IF v_attribute_value IS NULL THEN
        SELECT am.default_value INTO v_attribute_value
        FROM attribute_master am
        JOIN function_master fum ON am.function_id = fum.function_id
        JOIN feature_master fm ON fum.feature_id = fm.feature_id
        JOIN layout_master lm ON fm.layout_id = lm.layout_id
        JOIN screen_master sm ON lm.screen_id = sm.screen_id
        JOIN subproduct_master spm ON sm.subproduct_id = spm.subproduct_id
        JOIN product_master pm ON spm.product_id = pm.product_id
        JOIN domain_master dm ON pm.domain_id = dm.domain_id
        WHERE dm.slug || '.' || pm.slug || '.' || spm.slug || '.' || sm.slug || '.' || lm.slug || '.' || fm.slug || '.' || fum.slug || '.' || am.slug = p_attribute_path;
    END IF;
    
    RETURN v_attribute_value;
END;
$$ LANGUAGE plpgsql;

-- Trigger for updated_at timestamps
CREATE TRIGGER update_tier_master_updated_at 
    BEFORE UPDATE ON tier_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tier_entitlement_config_updated_at 
    BEFORE UPDATE ON tier_entitlement_config 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_role_master_updated_at 
    BEFORE UPDATE ON role_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_role_entitlement_override_updated_at 
    BEFORE UPDATE ON role_entitlement_override 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_feature_flag_updated_at 
    BEFORE UPDATE ON feature_flag 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_quota_updated_at 
    BEFORE UPDATE ON user_quota 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
