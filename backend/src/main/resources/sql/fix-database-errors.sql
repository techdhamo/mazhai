-- Fix Database Errors and Missing Constraints
-- Addresses issues with role_entitlement_override and other missing elements

-- Fix role_entitlement_override table (was missing due to UUID type mismatch)
DROP TABLE IF EXISTS role_entitlement_override CASCADE;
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

-- Create indexes for role_entitlement_override
CREATE INDEX IF NOT EXISTS idx_role_entitlement_override_role_id ON role_entitlement_override(role_id);
CREATE INDEX IF NOT EXISTS idx_role_entitlement_override_path ON role_entitlement_override(entitlement_path);

-- Add missing triggers for role_entitlement_override
CREATE TRIGGER update_role_entitlement_override_updated_at 
    BEFORE UPDATE ON role_entitlement_override 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Fix tier_master table structure to match existing data
ALTER TABLE tier_master 
ADD COLUMN IF NOT EXISTS display_name VARCHAR(50),
ADD COLUMN IF NOT EXISTS description TEXT,
ADD COLUMN IF NOT EXISTS max_api_calls_per_hour INTEGER DEFAULT 100,
ADD COLUMN IF NOT EXISTS max_file_upload_mb INTEGER DEFAULT 10,
ADD COLUMN IF NOT EXISTS max_concurrent_sessions INTEGER DEFAULT 1,
ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

-- Update existing tier records with proper values
UPDATE tier_master SET 
    display_name = CASE 
        WHEN tier_name = 'GUEST' THEN 'Guest User'
        WHEN tier_name = 'FREE' THEN 'Free Tier'
        WHEN tier_name = 'PRO' THEN 'Pro Tier'
        ELSE tier_name
    END,
    description = CASE 
        WHEN tier_name = 'GUEST' THEN 'Limited access for anonymous users'
        WHEN tier_name = 'FREE' THEN 'Basic features with reasonable limits'
        WHEN tier_name = 'PRO' THEN 'Advanced features with higher limits'
        ELSE 'Standard user tier'
    END,
    max_api_calls_per_hour = CASE 
        WHEN tier_name = 'GUEST' THEN 50
        WHEN tier_name = 'FREE' THEN 1000
        WHEN tier_name = 'PRO' THEN 10000
        ELSE 100
    END,
    max_file_upload_mb = CASE 
        WHEN tier_name = 'GUEST' THEN 1
        WHEN tier_name = 'FREE' THEN 10
        WHEN tier_name = 'PRO' THEN 100
        ELSE 10
    END,
    max_concurrent_sessions = CASE 
        WHEN tier_name = 'GUEST' THEN 1
        WHEN tier_name = 'FREE' THEN 3
        WHEN tier_name = 'PRO' THEN 10
        ELSE 1
    END,
    is_active = TRUE,
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = CURRENT_TIMESTAMP
WHERE display_name IS NULL;

-- Add missing columns to user_master if they don't exist
ALTER TABLE user_master 
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

-- Update user_master created_at for existing records
UPDATE user_master SET 
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = CURRENT_TIMESTAMP
WHERE created_at IS NULL;

-- Fix any missing foreign key constraints in user_role
ALTER TABLE user_role 
ADD CONSTRAINT IF NOT EXISTS fk_user_role_user_id 
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE,
ADD CONSTRAINT IF NOT EXISTS fk_user_role_role_id 
    FOREIGN KEY (role_id) REFERENCES role_master(role_id) ON DELETE CASCADE;

-- Fix user_feature_flag constraints
ALTER TABLE user_feature_flag 
ADD CONSTRAINT IF NOT EXISTS fk_user_feature_flag_user_id 
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE,
ADD CONSTRAINT IF NOT EXISTS fk_user_feature_flag_flag_id 
    FOREIGN KEY (flag_id) REFERENCES feature_flag(flag_id) ON DELETE CASCADE;

-- Fix api_rate_limit constraints
ALTER TABLE api_rate_limit 
ADD CONSTRAINT IF NOT EXISTS fk_api_rate_limit_user_id 
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE,
ADD CONSTRAINT IF NOT EXISTS fk_api_rate_limit_tier_id 
    FOREIGN KEY (tier_id) REFERENCES tier_master(tier_id);

-- Fix user_quota constraints
ALTER TABLE user_quota 
ADD CONSTRAINT IF NOT EXISTS fk_user_quota_user_id 
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE,
ADD CONSTRAINT IF NOT EXISTS fk_user_quota_tier_id 
    FOREIGN KEY (tier_id) REFERENCES tier_master(tier_id);

-- Add missing updated_at trigger to tier_master
CREATE TRIGGER update_tier_master_updated_at_fixed 
    BEFORE UPDATE ON tier_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Create missing views and fix existing ones
DROP VIEW IF EXISTS entitlement_path_view CASCADE;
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

-- Verify the fixes
SELECT 'Database Fixes Applied' as status,
       (SELECT COUNT(*) FROM tier_master) as tier_count,
       (SELECT COUNT(*) FROM role_entitlement_override) as role_override_count,
       (SELECT COUNT(*) FROM information_schema.table_constraints 
        WHERE table_name = 'user_role' AND constraint_type = 'FOREIGN KEY') as user_role_fks,
       (SELECT COUNT(*) FROM information_schema.table_constraints 
        WHERE table_name = 'entitlement_path_view' AND constraint_type = 'CHECK') as view_checks;
