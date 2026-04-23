-- MEAF: Mazhai Entitlement & Authorization Framework
-- PostgreSQL Schema for normalized policy store

-- 1. Entitlement Catalog: Master list of all entitlement points
CREATE TABLE entitlement_catalog (
    id VARCHAR(255) PRIMARY KEY,
    path VARCHAR(500) UNIQUE NOT NULL,
    path_level VARCHAR(50) NOT NULL CHECK (path_level IN ('domain', 'product', 'sub-product', 'screen', 'layout', 'feature', 'function', 'attribute')),
    parent_path VARCHAR(500),
    display_name VARCHAR(255) NOT NULL,
    description TEXT,
    default_grant_status VARCHAR(10) NOT NULL CHECK (default_grant_status IN ('ALLOW', 'DENY')),
    default_attributes JSONB DEFAULT '{}',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key to parent
    FOREIGN KEY (parent_path) REFERENCES entitlement_catalog(path) ON DELETE CASCADE
);

-- Index for fast path lookups
CREATE INDEX idx_catalog_path ON entitlement_catalog(path);
CREATE INDEX idx_catalog_parent_path ON entitlement_catalog(parent_path);
CREATE INDEX idx_catalog_path_level ON entitlement_catalog(path_level);

-- 2. Tier Policies: Maps tiers to catalog entries
CREATE TABLE tier_policies (
    id VARCHAR(255) PRIMARY KEY,
    tier VARCHAR(10) NOT NULL CHECK (tier IN ('GUEST', 'FREE', 'PRO')),
    catalog_path VARCHAR(500) NOT NULL,
    grant_status VARCHAR(10) NOT NULL CHECK (grant_status IN ('ALLOW', 'DENY')),
    attribute_values JSONB DEFAULT '{}',
    priority INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key to catalog
    FOREIGN KEY (catalog_path) REFERENCES entitlement_catalog(path) ON DELETE CASCADE,
    
    -- Unique constraint: one policy per tier per path
    UNIQUE(tier, catalog_path)
);

-- Index for fast tier lookups
CREATE INDEX idx_tier_policies_tier ON tier_policies(tier);
CREATE INDEX idx_tier_policies_path ON tier_policies(catalog_path);
CREATE INDEX idx_tier_policies_tier_path ON tier_policies(tier, catalog_path);

-- 3. User Overrides: User-specific entitlement grants
CREATE TABLE user_overrides (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    catalog_path VARCHAR(500) NOT NULL,
    grant_status VARCHAR(10) NOT NULL CHECK (grant_status IN ('ALLOW', 'DENY')),
    attribute_values JSONB DEFAULT '{}',
    reason VARCHAR(500),
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key to catalog
    FOREIGN KEY (catalog_path) REFERENCES entitlement_catalog(path) ON DELETE CASCADE
);

-- Index for fast user lookups
CREATE INDEX idx_user_overrides_user_id ON user_overrides(user_id);
CREATE INDEX idx_user_overrides_path ON user_overrides(catalog_path);
CREATE INDEX idx_user_overrides_user_path ON user_overrides(user_id, catalog_path);
CREATE INDEX idx_user_overrides_expires_at ON user_overrides(expires_at) WHERE expires_at IS NOT NULL;

-- 4. SEM Cache: Store generated manifests for quick retrieval
CREATE TABLE sem_cache (
    user_id VARCHAR(255) PRIMARY KEY,
    tier VARCHAR(10) NOT NULL,
    manifest JSONB NOT NULL,
    version VARCHAR(50) NOT NULL,
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Index for cache invalidation
CREATE INDEX idx_sem_cache_expires_at ON sem_cache(expires_at);
CREATE INDEX idx_sem_cache_version ON sem_cache(version);

-- 5. Audit Log: Track entitlement checks and changes
CREATE TABLE entitlement_audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255),
    action VARCHAR(50) NOT NULL,
    catalog_path VARCHAR(500),
    result VARCHAR(10),
    metadata JSONB DEFAULT '{}',
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Index for audit queries
CREATE INDEX idx_audit_user_id ON entitlement_audit_log(user_id);
CREATE INDEX idx_audit_created_at ON entitlement_audit_log(created_at);
CREATE INDEX idx_audit_action ON entitlement_audit_log(action);

-- Trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_catalog_updated_at BEFORE UPDATE ON entitlement_catalog
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tier_policies_updated_at BEFORE UPDATE ON tier_policies
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_overrides_updated_at BEFORE UPDATE ON user_overrides
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sem_cache_updated_at BEFORE UPDATE ON sem_cache
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
