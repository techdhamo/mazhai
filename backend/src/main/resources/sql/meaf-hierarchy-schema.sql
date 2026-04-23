-- MEAF: Mazhai Entitlement & Authorization Framework
-- 8-Layer Hierarchy Schema: Domain -> Product -> SubProduct -> Screen -> Layout -> Feature -> Function -> Attribute

-- Level 1: Domain Master (e.g., Tools, Learn, Blog)
CREATE TABLE IF NOT EXISTS domain_master (
    domain_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Level 2: Product Master (e.g., Hash Generator, JWT Decoder)
CREATE TABLE IF NOT EXISTS product_master (
    product_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    domain_id UUID NOT NULL REFERENCES domain_master(domain_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(domain_id, slug)
);

-- Level 3: Sub-Product Master (e.g., SHA256, Bcrypt, MD5)
CREATE TABLE IF NOT EXISTS subproduct_master (
    subproduct_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES product_master(product_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(product_id, slug)
);

-- Level 4: Screen Master (e.g., Dashboard, Tool Workspace)
CREATE TABLE IF NOT EXISTS screen_master (
    screen_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subproduct_id UUID NOT NULL REFERENCES subproduct_master(subproduct_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(subproduct_id, slug)
);

-- Level 5: Layout Master (e.g., Sidebar, Main Panel, Settings Modal)
CREATE TABLE IF NOT EXISTS layout_master (
    layout_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    screen_id UUID NOT NULL REFERENCES screen_master(screen_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(screen_id, slug)
);

-- Level 6: Feature Master (e.g., File Upload, History Sync)
CREATE TABLE IF NOT EXISTS feature_master (
    feature_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    layout_id UUID NOT NULL REFERENCES layout_master(layout_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(layout_id, slug)
);

-- Level 7: Function Master (e.g., execute_hash, copy_output)
CREATE TABLE IF NOT EXISTS function_master (
    function_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    feature_id UUID NOT NULL REFERENCES feature_master(feature_id) ON DELETE CASCADE,
    slug VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(feature_id, slug)
);

-- Level 8: Attribute Master (e.g., max_bytes, allowed_chars)
CREATE TABLE IF NOT EXISTS attribute_master (
    attribute_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    function_id UUID NOT NULL REFERENCES function_master(function_id) ON DELETE CASCADE,
    slug VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    data_type VARCHAR(20) NOT NULL, -- STRING, INTEGER, BOOLEAN, JSON, NUMBER
    default_value JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(function_id, slug)
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_domain_master_slug ON domain_master(slug);
CREATE INDEX IF NOT EXISTS idx_product_master_domain_id ON product_master(domain_id);
CREATE INDEX IF NOT EXISTS idx_product_master_slug ON product_master(slug);
CREATE INDEX IF NOT EXISTS idx_subproduct_master_product_id ON subproduct_master(product_id);
CREATE INDEX IF NOT EXISTS idx_subproduct_master_slug ON subproduct_master(slug);
CREATE INDEX IF NOT EXISTS idx_screen_master_subproduct_id ON screen_master(subproduct_id);
CREATE INDEX IF NOT EXISTS idx_screen_master_slug ON screen_master(slug);
CREATE INDEX IF NOT EXISTS idx_layout_master_screen_id ON layout_master(screen_id);
CREATE INDEX IF NOT EXISTS idx_layout_master_slug ON layout_master(slug);
CREATE INDEX IF NOT EXISTS idx_feature_master_layout_id ON feature_master(layout_id);
CREATE INDEX IF NOT EXISTS idx_feature_master_slug ON feature_master(slug);
CREATE INDEX IF NOT EXISTS idx_function_master_feature_id ON function_master(feature_id);
CREATE INDEX IF NOT EXISTS idx_function_master_slug ON function_master(slug);
CREATE INDEX IF NOT EXISTS idx_attribute_master_function_id ON attribute_master(function_id);
CREATE INDEX IF NOT EXISTS idx_attribute_master_slug ON attribute_master(slug);

-- Create view for complete hierarchy path
CREATE OR REPLACE VIEW meaf_hierarchy_view AS
SELECT 
    dm.domain_id,
    dm.slug as domain_slug,
    dm.name as domain_name,
    pm.product_id,
    pm.slug as product_slug,
    pm.name as product_name,
    spm.subproduct_id,
    spm.slug as subproduct_slug,
    spm.name as subproduct_name,
    sm.screen_id,
    sm.slug as screen_slug,
    sm.name as screen_name,
    lm.layout_id,
    lm.slug as layout_slug,
    lm.name as layout_name,
    fm.feature_id,
    fm.slug as feature_slug,
    fm.name as feature_name,
    fum.function_id,
    fum.slug as function_slug,
    fum.name as function_name,
    am.attribute_id,
    am.slug as attribute_slug,
    am.name as attribute_name,
    am.data_type,
    am.default_value,
    -- Build the full entitlement path
    dm.slug || '.' || pm.slug || '.' || spm.slug || '.' || sm.slug || '.' || 
    lm.slug || '.' || fm.slug || '.' || fum.slug as full_path,
    dm.slug || '.' || pm.slug || '.' || spm.slug || '.' || sm.slug || '.' || 
    lm.slug || '.' || fm.slug || '.' || fum.slug || '.' || am.slug as attribute_path
FROM domain_master dm
LEFT JOIN product_master pm ON dm.domain_id = pm.domain_id
LEFT JOIN subproduct_master spm ON pm.product_id = spm.product_id
LEFT JOIN screen_master sm ON spm.subproduct_id = sm.screen_id
LEFT JOIN layout_master lm ON sm.screen_id = lm.screen_id
LEFT JOIN feature_master fm ON lm.layout_id = fm.feature_id
LEFT JOIN function_master fum ON fm.feature_id = fum.function_id
LEFT JOIN attribute_master am ON fum.function_id = am.function_id;

-- Create function to get full hierarchy path
CREATE OR REPLACE FUNCTION get_entitlement_path(
    p_domain_slug VARCHAR,
    p_product_slug VARCHAR,
    p_subproduct_slug VARCHAR,
    p_screen_slug VARCHAR,
    p_layout_slug VARCHAR,
    p_feature_slug VARCHAR,
    p_function_slug VARCHAR
) RETURNS TEXT AS $$
BEGIN
    RETURN p_domain_slug || '.' || p_product_slug || '.' || p_subproduct_slug || 
           '.' || p_screen_slug || '.' || p_layout_slug || '.' || 
           p_feature_slug || '.' || p_function_slug;
END;
$$ LANGUAGE plpgsql;

-- Create function to validate hierarchy path
CREATE OR REPLACE FUNCTION is_valid_hierarchy_path(path TEXT) RETURNS BOOLEAN AS $$
DECLARE
    path_parts TEXT[];
    domain_exists BOOLEAN;
BEGIN
    path_parts := string_to_array(path, '.');
    
    IF array_length(path_parts, 1) < 2 THEN
        RETURN FALSE;
    END IF;
    
    -- Check if domain exists
    SELECT EXISTS(SELECT 1 FROM domain_master WHERE slug = path_parts[1]) INTO domain_exists;
    
    RETURN domain_exists;
END;
$$ LANGUAGE plpgsql;

-- Create trigger for updated_at timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply triggers to all master tables
CREATE TRIGGER update_domain_master_updated_at 
    BEFORE UPDATE ON domain_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_product_master_updated_at 
    BEFORE UPDATE ON product_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_subproduct_master_updated_at 
    BEFORE UPDATE ON subproduct_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_screen_master_updated_at 
    BEFORE UPDATE ON screen_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_layout_master_updated_at 
    BEFORE UPDATE ON layout_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_feature_master_updated_at 
    BEFORE UPDATE ON feature_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_function_master_updated_at 
    BEFORE UPDATE ON function_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_attribute_master_updated_at 
    BEFORE UPDATE ON attribute_master 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
