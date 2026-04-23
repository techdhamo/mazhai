-- ============================================================================
-- MEAF: Recursive CTE to Flatten Hierarchy into SEM
-- This query builds the complete entitlement path for a user's tier
-- ============================================================================

/**
 * Generate Signed Entitlement Manifest (SEM) for a user
 * 
 * Parameters:
 *   - p_user_id: UUID of the user
 *   - p_tier_id: INT tier ID (1=GUEST, 2=FREE, 3=PRO)
 * 
 * Returns: Flattened entitlement paths with attributes
 */

CREATE OR REPLACE FUNCTION generate_user_sem(p_user_id UUID, p_tier_id INT)
RETURNS TABLE (
    entitlement_path TEXT,
    is_enabled BOOLEAN,
    attribute_value JSONB,
    source VARCHAR(20) -- 'TIER', 'USER_OVERRIDE', 'DEFAULT'
) AS $$
BEGIN
    RETURN QUERY
    
    WITH RECURSIVE hierarchy_paths AS (
        -- Level 1: Domain
        SELECT 
            d.domain_id::TEXT AS ref_id,
            'DOMAIN' AS level_type,
            d.slug AS path,
            d.slug AS full_path,
            1 AS level_num,
            NULL::JSONB AS default_value
        FROM DOMAIN_MASTER d
        
        UNION ALL
        
        -- Level 2: Product
        SELECT 
            p.product_id::TEXT,
            'PRODUCT',
            p.slug,
            hp.full_path || '.' || p.slug,
            2,
            NULL::JSONB
        FROM PRODUCT_MASTER p
        JOIN hierarchy_paths hp ON p.domain_id::TEXT = hp.ref_id AND hp.level_num = 1
        
        UNION ALL
        
        -- Level 3: Sub-Product
        SELECT 
            sp.subproduct_id::TEXT,
            'SUBPRODUCT',
            sp.slug,
            hp.full_path || '.' || sp.slug,
            3,
            NULL::JSONB
        FROM SUBPRODUCT_MASTER sp
        JOIN hierarchy_paths hp ON sp.product_id::TEXT = hp.ref_id AND hp.level_num = 2
        
        UNION ALL
        
        -- Level 4: Screen
        SELECT 
            sc.screen_id::TEXT,
            'SCREEN',
            sc.slug,
            hp.full_path || '.' || sc.slug,
            4,
            NULL::JSONB
        FROM SCREEN_MASTER sc
        JOIN hierarchy_paths hp ON sc.subproduct_id::TEXT = hp.ref_id AND hp.level_num = 3
        
        UNION ALL
        
        -- Level 5: Layout
        SELECT 
            l.layout_id::TEXT,
            'LAYOUT',
            l.slug,
            hp.full_path || '.' || l.slug,
            5,
            NULL::JSONB
        FROM LAYOUT_MASTER l
        JOIN hierarchy_paths hp ON l.screen_id::TEXT = hp.ref_id AND hp.level_num = 4
        
        UNION ALL
        
        -- Level 6: Feature
        SELECT 
            f.feature_id::TEXT,
            'FEATURE',
            f.slug,
            hp.full_path || '.' || f.slug,
            6,
            NULL::JSONB
        FROM FEATURE_MASTER f
        JOIN hierarchy_paths hp ON f.layout_id::TEXT = hp.ref_id AND hp.level_num = 5
        
        UNION ALL
        
        -- Level 7: Function
        SELECT 
            fn.function_id::TEXT,
            'FUNCTION',
            fn.slug,
            hp.full_path || '.' || fn.slug,
            7,
            NULL::JSONB
        FROM FUNCTION_MASTER fn
        JOIN hierarchy_paths hp ON fn.feature_id::TEXT = hp.ref_id AND hp.level_num = 6
        
        UNION ALL
        
        -- Level 8: Attribute
        SELECT 
            a.attribute_id::TEXT,
            'ATTRIBUTE',
            a.slug,
            hp.full_path || '.' || a.slug,
            8,
            a.default_value
        FROM ATTRIBUTE_MASTER a
        JOIN hierarchy_paths hp ON a.function_id::TEXT = hp.ref_id AND hp.level_num = 7
    ),
    
    -- Get tier-based entitlements
    tier_entitlements AS (
        SELECT 
            hp.full_path,
            COALESCE(tec.is_enabled, TRUE) AS is_enabled,
            COALESCE(tec.attribute_value, hp.default_value) AS attribute_value,
            'TIER' AS source,
            COALESCE(tec.priority, 0) AS priority
        FROM hierarchy_paths hp
        LEFT JOIN TIER_ENTITLEMENT_CONFIG tec 
            ON tec.tier_id = p_tier_id 
            AND tec.entitlement_type = hp.level_type 
            AND tec.entitlement_ref_id::TEXT = hp.ref_id
    ),
    
    -- Get user-specific overrides
    user_overrides AS (
        SELECT 
            hp.full_path,
            ueo.is_enabled,
            ueo.attribute_value,
            'USER_OVERRIDE' AS source,
            999 AS priority -- User overrides have highest priority
        FROM hierarchy_paths hp
        JOIN USER_ENTITLEMENT_OVERRIDE ueo 
            ON ueo.user_id = p_user_id 
            AND ueo.entitlement_type = hp.level_type 
            AND ueo.entitlement_ref_id::TEXT = hp.ref_id
            AND (ueo.expires_at IS NULL OR ueo.expires_at > CURRENT_TIMESTAMP)
    ),
    
    -- Combine tier and user overrides (user overrides win)
    combined_entitlements AS (
        SELECT * FROM tier_entitlements
        UNION ALL
        SELECT * FROM user_overrides
    ),
    
    -- Select highest priority for each path
    final_entitlements AS (
        SELECT DISTINCT ON (full_path)
            full_path AS entitlement_path,
            is_enabled,
            attribute_value,
            source
        FROM combined_entitlements
        ORDER BY full_path, priority DESC
    )
    
    SELECT * FROM final_entitlements
    ORDER BY entitlement_path;
    
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- HELPER FUNCTION: Get Attribute Value
-- ============================================================================

CREATE OR REPLACE FUNCTION get_attribute_value(
    p_user_id UUID,
    p_tier_id INT,
    p_attribute_path TEXT
)
RETURNS JSONB AS $$
DECLARE
    v_attribute_value JSONB;
BEGIN
    SELECT attribute_value INTO v_attribute_value
    FROM generate_user_sem(p_user_id, p_tier_id)
    WHERE entitlement_path = p_attribute_path
    LIMIT 1;
    
    RETURN v_attribute_value;
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- HELPER FUNCTION: Check Access
-- ============================================================================

CREATE OR REPLACE FUNCTION check_access(
    p_user_id UUID,
    p_tier_id INT,
    p_entitlement_path TEXT
)
RETURNS BOOLEAN AS $$
DECLARE
    v_is_enabled BOOLEAN;
BEGIN
    -- Check exact path
    SELECT is_enabled INTO v_is_enabled
    FROM generate_user_sem(p_user_id, p_tier_id)
    WHERE entitlement_path = p_entitlement_path
    LIMIT 1;
    
    -- If not found, check parent paths (inheritance)
    IF v_is_enabled IS NULL THEN
        WITH path_parts AS (
            SELECT unnest(string_to_array(p_entitlement_path, '.')) AS part,
                   generate_series(1, array_length(string_to_array(p_entitlement_path, '.'), 1)) AS pos
        ),
        parent_paths AS (
            SELECT array_to_string(array_agg(part ORDER BY pos), '.') AS parent_path
            FROM path_parts
            GROUP BY pos
            HAVING pos < (SELECT MAX(pos) FROM path_parts)
            ORDER BY pos DESC
        )
        SELECT is_enabled INTO v_is_enabled
        FROM generate_user_sem(p_user_id, p_tier_id)
        WHERE entitlement_path IN (SELECT parent_path FROM parent_paths)
        ORDER BY length(entitlement_path) DESC
        LIMIT 1;
    END IF;
    
    RETURN COALESCE(v_is_enabled, FALSE);
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- EXAMPLE USAGE
-- ============================================================================

-- Generate SEM for a GUEST user (tier_id = 1)
-- SELECT * FROM generate_user_sem('00000000-0000-0000-0000-000000000000'::UUID, 1);

-- Check if user can access SHA-256 file hashing
-- SELECT check_access('00000000-0000-0000-0000-000000000000'::UUID, 1, 'tools.hash-generator.sha256.file-hashing');

-- Get max file upload size for a PRO user
-- SELECT get_attribute_value('00000000-0000-0000-0000-000000000000'::UUID, 3, 'tools.hash-generator.sha256.main-workspace.input-panel.file-hashing.sha256_file_hash_execute.max_file_upload_bytes');
