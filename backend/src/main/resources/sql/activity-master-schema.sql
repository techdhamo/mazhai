-- Activity Master Schema
-- Central repository for activity definitions and descriptions

-- Create activity_master table
CREATE TABLE IF NOT EXISTS activity_master (
    activity_id VARCHAR(50) PRIMARY KEY,
    activity_name VARCHAR(100) NOT NULL,
    activity_description TEXT NOT NULL,
    activity_category VARCHAR(30) NOT NULL,
    activity_subcategory VARCHAR(50),
    entity_type VARCHAR(50),
    default_risk_score INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    is_guest_accessible BOOLEAN DEFAULT FALSE,
    requires_authentication BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_activity_category 
        CHECK (activity_category IN ('AUTH', 'TOOLS', 'CONTENT', 'TUTORIALS', 'PRODUCTS', 'ACCOUNT', 'SYSTEM', 'SECURITY'))
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_activity_master_category ON activity_master(activity_category);
CREATE INDEX IF NOT EXISTS idx_activity_master_entity_type ON activity_master(entity_type);
CREATE INDEX IF NOT EXISTS idx_activity_master_is_active ON activity_master(is_active);

-- Insert predefined activities
INSERT INTO activity_master (activity_id, activity_name, activity_description, activity_category, activity_subcategory, entity_type, default_risk_score, is_guest_accessible, requires_authentication) VALUES
-- Authentication activities
('GUEST_VISIT', 'Guest Visit', 'Anonymous user visits the application', 'AUTH', 'VISIT', NULL, 0, TRUE, FALSE),
('LOGIN', 'User Login', 'User authenticates with credentials', 'AUTH', 'AUTHENTICATION', 'USER', 10, FALSE, TRUE),
('REGISTER', 'User Registration', 'New user creates account', 'AUTH', 'AUTHENTICATION', 'USER', 5, FALSE, TRUE),
('LOGOUT', 'User Logout', 'User ends session', 'AUTH', 'AUTHENTICATION', 'USER', 0, FALSE, TRUE),
('PASSWORD_CHANGE', 'Password Change', 'User updates password', 'AUTH', 'SECURITY', 'USER', 15, FALSE, TRUE),

-- Tool activities
('TOOL_USAGE', 'Tool Usage', 'User interacts with a tool', 'TOOLS', 'INTERACTION', 'TOOL', 5, TRUE, FALSE),
('HASH_GENERATE', 'Hash Generation', 'User generates hash values', 'TOOLS', 'HASH', 'TOOL', 5, TRUE, FALSE),
('JWT_DECODE', 'JWT Decoding', 'User decodes JWT tokens', 'TOOLS', 'JWT', 'TOOL', 10, TRUE, FALSE),
('FILE_CONVERT', 'File Conversion', 'User converts file formats', 'TOOLS', 'UTILITY', 'TOOL', 5, TRUE, FALSE),
('DATA_ENCRYPT', 'Data Encryption', 'User encrypts data', 'TOOLS', 'SECURITY', 'TOOL', 10, TRUE, FALSE),

-- Content activities
('CONTENT_VIEW', 'Content View', 'User views content', 'CONTENT', 'CONSUMPTION', 'CONTENT', 0, TRUE, FALSE),
('CONTENT_CREATE', 'Content Creation', 'User creates new content', 'CONTENT', 'CREATION', 'CONTENT', 5, FALSE, TRUE),
('CONTENT_EDIT', 'Content Edit', 'User modifies existing content', 'CONTENT', 'MODIFICATION', 'CONTENT', 10, FALSE, TRUE),
('CONTENT_DELETE', 'Content Deletion', 'User removes content', 'CONTENT', 'MODIFICATION', 'CONTENT', 30, FALSE, TRUE),
('CONTENT_LIKE', 'Content Like', 'User likes content', 'CONTENT', 'INTERACTION', 'CONTENT', 0, TRUE, FALSE),
('CONTENT_COMMENT', 'Content Comment', 'User comments on content', 'CONTENT', 'INTERACTION', 'CONTENT', 5, TRUE, FALSE),
('CONTENT_SHARE', 'Content Share', 'User shares content', 'CONTENT', 'INTERACTION', 'CONTENT', 5, TRUE, FALSE),
('CONTENT_DOWNLOAD', 'Content Download', 'User downloads content', 'CONTENT', 'CONSUMPTION', 'CONTENT', 10, TRUE, FALSE),

-- Tutorial activities
('TUTORIAL_START', 'Tutorial Start', 'User begins tutorial', 'TUTORIALS', 'PROGRESS', 'TUTORIAL', 0, TRUE, FALSE),
('TUTORIAL_COMPLETE', 'Tutorial Complete', 'User finishes tutorial', 'TUTORIALS', 'PROGRESS', 'TUTORIAL', 5, TRUE, FALSE),
('TUTORIAL_PROGRESS', 'Tutorial Progress', 'User advances in tutorial', 'TUTORIALS', 'PROGRESS', 'TUTORIAL', 0, TRUE, FALSE),

-- Product activities
('PRODUCT_PURCHASE', 'Product Purchase', 'User buys product', 'PRODUCTS', 'TRANSACTION', 'PRODUCT', 20, FALSE, TRUE),
('PRODUCT_ACCESS', 'Product Access', 'User accesses purchased product', 'PRODUCTS', 'USAGE', 'PRODUCT', 5, FALSE, TRUE),
('PRODUCT_UPGRADE', 'Product Upgrade', 'User upgrades product tier', 'PRODUCTS', 'TRANSACTION', 'PRODUCT', 15, FALSE, TRUE),

-- Account activities
('ACCOUNT_UPDATE', 'Account Update', 'User updates account information', 'ACCOUNT', 'MODIFICATION', 'USER', 10, FALSE, TRUE),
('PROFILE_CHANGE', 'Profile Change', 'User modifies profile', 'ACCOUNT', 'MODIFICATION', 'USER', 5, FALSE, TRUE),
('SETTING_CHANGE', 'Setting Change', 'User changes preferences', 'ACCOUNT', 'MODIFICATION', 'USER', 5, FALSE, TRUE),

-- System activities
('SECURITY_EVENT', 'Security Event', 'Security-related event occurs', 'SECURITY', 'MONITORING', NULL, 50, FALSE, FALSE),
('ERROR_EVENT', 'Error Event', 'System error occurs', 'SYSTEM', 'MONITORING', NULL, 30, FALSE, FALSE),
('SYSTEM_EVENT', 'System Event', 'General system event', 'SYSTEM', 'MONITORING', NULL, 10, FALSE, FALSE)

ON CONFLICT (activity_id) DO NOTHING;

-- Create view for active activities
CREATE VIEW active_activities AS
SELECT 
    activity_id,
    activity_name,
    activity_description,
    activity_category,
    activity_subcategory,
    entity_type,
    default_risk_score,
    is_guest_accessible,
    requires_authentication
FROM activity_master 
WHERE is_active = TRUE
ORDER BY activity_category, activity_name;

-- Create function to get activity description
CREATE OR REPLACE FUNCTION get_activity_description(activity_id VARCHAR)
RETURNS TEXT AS $$
BEGIN
    RETURN (
        SELECT activity_description 
        FROM activity_master 
        WHERE activity_id = get_activity_description.activity_id 
        AND is_active = TRUE
    );
END;
$$ LANGUAGE plpgsql;

-- Create function to validate activity type
CREATE OR REPLACE FUNCTION is_valid_activity_type(activity_id VARCHAR)
RETURNS BOOLEAN AS $$
BEGIN
    RETURN EXISTS (
        SELECT 1 
        FROM activity_master 
        WHERE activity_id = is_valid_activity_type.activity_id 
        AND is_active = TRUE
    );
END;
$$ LANGUAGE plpgsql;

-- Create function to get activity risk score
CREATE OR REPLACE FUNCTION get_activity_risk_score(activity_id VARCHAR)
RETURNS INTEGER AS $$
BEGIN
    RETURN COALESCE((
        SELECT default_risk_score 
        FROM activity_master 
        WHERE activity_id = get_activity_risk_score.activity_id 
        AND is_active = TRUE
    ), 0);
END;
$$ LANGUAGE plpgsql;

-- Grant permissions
-- GRANT SELECT ON activity_master TO analytics_role;
-- GRANT SELECT ON active_activities TO analytics_role;
