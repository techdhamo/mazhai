-- ============================================================================
-- MEAF: Mazhai Entitlement & Authorization Framework
-- Normalized Metadata Policy Store with 8-Layer Hierarchy
-- ============================================================================

-- ============================================================================
-- CORE MASTER TABLES (The Catalog)
-- ============================================================================

-- Level 1: Domain (e.g., Tools, Learn, Blog)
CREATE TABLE DOMAIN_MASTER (
    domain_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Level 2: Product (e.g., Hash Generator, JWT Decoder)
CREATE TABLE PRODUCT_MASTER (
    product_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    domain_id UUID REFERENCES DOMAIN_MASTER(domain_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(domain_id, slug)
);

-- Level 3: Sub-Product (e.g., SHA256, Bcrypt, MD5)
CREATE TABLE SUBPRODUCT_MASTER (
    subproduct_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID REFERENCES PRODUCT_MASTER(product_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(product_id, slug)
);

-- Level 4: Screen (e.g., Dashboard, Tool Workspace)
CREATE TABLE SCREEN_MASTER (
    screen_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subproduct_id UUID REFERENCES SUBPRODUCT_MASTER(subproduct_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(subproduct_id, slug)
);

-- Level 5: Layout (e.g., Sidebar, Main Panel, Settings Modal)
CREATE TABLE LAYOUT_MASTER (
    layout_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    screen_id UUID REFERENCES SCREEN_MASTER(screen_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(screen_id, slug)
);

-- Level 6: Feature (e.g., File Upload, History Sync)
CREATE TABLE FEATURE_MASTER (
    feature_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    layout_id UUID REFERENCES LAYOUT_MASTER(layout_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(layout_id, slug)
);

-- Level 7: Function (e.g., execute_hash, copy_output)
CREATE TABLE FUNCTION_MASTER (
    function_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    feature_id UUID REFERENCES FEATURE_MASTER(feature_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(feature_id, slug)
);

-- Level 8: Attribute (e.g., max_bytes, allowed_chars)
CREATE TABLE ATTRIBUTE_MASTER (
    attribute_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    function_id UUID REFERENCES FUNCTION_MASTER(function_id) ON DELETE CASCADE,
    slug VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    default_value JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(function_id, slug)
);

-- ============================================================================
-- USER, SUBSCRIPTION & MAPPING TABLES
-- ============================================================================

-- User Tiers (GUEST, FREE, PRO)
CREATE TABLE TIER_MASTER (
    tier_id INT PRIMARY KEY,
    tier_name VARCHAR(20) UNIQUE NOT NULL, -- 'GUEST', 'FREE', 'PRO'
    display_name VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- User Profiles
CREATE TABLE USER_MASTER (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE,
    current_tier_id INT REFERENCES TIER_MASTER(tier_id),
    tier_expires_at TIMESTAMP WITH TIME ZONE, -- NULL for permanent tiers
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Entitlement Mapping (The Policy Engine)
CREATE TABLE TIER_ENTITLEMENT_CONFIG (
    id SERIAL PRIMARY KEY,
    tier_id INT REFERENCES TIER_MASTER(tier_id) ON DELETE CASCADE,
    entitlement_type VARCHAR(20) NOT NULL, -- 'DOMAIN', 'PRODUCT', 'SUBPRODUCT', 'SCREEN', 'LAYOUT', 'FEATURE', 'FUNCTION', 'ATTRIBUTE'
    entitlement_ref_id UUID NOT NULL, -- Points to the relevant Master ID
    is_enabled BOOLEAN DEFAULT TRUE,
    attribute_value JSONB, -- Override value for this tier (used for ATTRIBUTE type)
    priority INT DEFAULT 0, -- Higher priority wins in conflicts
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Ensure one config per tier per entitlement
    UNIQUE(tier_id, entitlement_type, entitlement_ref_id)
);

-- User-Specific Overrides (Referral Rewards, Beta Access)
CREATE TABLE USER_ENTITLEMENT_OVERRIDE (
    id SERIAL PRIMARY KEY,
    user_id UUID REFERENCES USER_MASTER(user_id) ON DELETE CASCADE,
    entitlement_type VARCHAR(20) NOT NULL,
    entitlement_ref_id UUID NOT NULL,
    is_enabled BOOLEAN DEFAULT TRUE,
    attribute_value JSONB,
    reason VARCHAR(500), -- e.g., 'Referral Reward', 'Beta Tester'
    expires_at TIMESTAMP WITH TIME ZONE, -- NULL for permanent
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- AUDIT ENGINE (The Accountability Log)
-- ============================================================================

CREATE TABLE AUDIT_MASTER (
    audit_id BIGSERIAL PRIMARY KEY,
    user_id UUID REFERENCES USER_MASTER(user_id),
    action_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    entitlement_path TEXT NOT NULL, -- e.g., "tools.hash-generator.sha256.execute"
    action_type VARCHAR(50) NOT NULL, -- 'ACCESS_GRANTED', 'ACCESS_DENIED', 'EXECUTION', 'ATTRIBUTE_READ'
    client_ip VARCHAR(45),
    user_agent TEXT,
    metadata JSONB, -- Detailed context of the action
    result VARCHAR(20), -- 'SUCCESS', 'DENIED', 'ERROR'
    
    -- Indexes for common queries
    INDEX idx_audit_user_id (user_id),
    INDEX idx_audit_timestamp (action_timestamp),
    INDEX idx_audit_action_type (action_type),
    INDEX idx_audit_path (entitlement_path)
);

-- ============================================================================
-- SEM CACHE (Performance Optimization)
-- ============================================================================

CREATE TABLE SEM_CACHE (
    user_id UUID PRIMARY KEY REFERENCES USER_MASTER(user_id) ON DELETE CASCADE,
    tier_id INT REFERENCES TIER_MASTER(tier_id),
    manifest_token TEXT NOT NULL, -- The signed JWT
    manifest_version VARCHAR(50) NOT NULL,
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_sem_expires_at (expires_at),
    INDEX idx_sem_version (manifest_version)
);

-- ============================================================================
-- INDEXES FOR PERFORMANCE
-- ============================================================================

-- Hierarchy traversal indexes
CREATE INDEX idx_product_domain ON PRODUCT_MASTER(domain_id);
CREATE INDEX idx_subproduct_product ON SUBPRODUCT_MASTER(product_id);
CREATE INDEX idx_screen_subproduct ON SCREEN_MASTER(subproduct_id);
CREATE INDEX idx_layout_screen ON LAYOUT_MASTER(screen_id);
CREATE INDEX idx_feature_layout ON FEATURE_MASTER(layout_id);
CREATE INDEX idx_function_feature ON FUNCTION_MASTER(feature_id);
CREATE INDEX idx_attribute_function ON ATTRIBUTE_MASTER(function_id);

-- Entitlement lookup indexes
CREATE INDEX idx_tier_config_tier ON TIER_ENTITLEMENT_CONFIG(tier_id);
CREATE INDEX idx_tier_config_type ON TIER_ENTITLEMENT_CONFIG(entitlement_type);
CREATE INDEX idx_tier_config_ref ON TIER_ENTITLEMENT_CONFIG(entitlement_ref_id);

-- User override indexes
CREATE INDEX idx_user_override_user ON USER_ENTITLEMENT_OVERRIDE(user_id);
CREATE INDEX idx_user_override_expires ON USER_ENTITLEMENT_OVERRIDE(expires_at) WHERE expires_at IS NOT NULL;

-- ============================================================================
-- TRIGGERS FOR UPDATED_AT
-- ============================================================================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_domain_updated_at BEFORE UPDATE ON DOMAIN_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_product_updated_at BEFORE UPDATE ON PRODUCT_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_subproduct_updated_at BEFORE UPDATE ON SUBPRODUCT_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_screen_updated_at BEFORE UPDATE ON SCREEN_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_layout_updated_at BEFORE UPDATE ON LAYOUT_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_feature_updated_at BEFORE UPDATE ON FEATURE_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_function_updated_at BEFORE UPDATE ON FUNCTION_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_attribute_updated_at BEFORE UPDATE ON ATTRIBUTE_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_updated_at BEFORE UPDATE ON USER_MASTER
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_tier_config_updated_at BEFORE UPDATE ON TIER_ENTITLEMENT_CONFIG
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_override_updated_at BEFORE UPDATE ON USER_ENTITLEMENT_OVERRIDE
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_sem_cache_updated_at BEFORE UPDATE ON SEM_CACHE
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
