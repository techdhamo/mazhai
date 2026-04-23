-- Basic Database Schema for Mazhai
-- Essential tables for authentication and content

-- Create user_master table
CREATE TABLE IF NOT EXISTS user_master (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    current_tier_id INTEGER,
    tier_expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create tier_master table
CREATE TABLE IF NOT EXISTS tier_master (
    tier_id INTEGER PRIMARY KEY,
    tier_name VARCHAR(20) UNIQUE NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Insert basic tiers
INSERT INTO tier_master (tier_id, tier_name, display_name, description) VALUES
(1, 'FREE', 'Free Tier', 'Basic access with limitations'),
(2, 'PRO', 'Pro Tier', 'Advanced features and higher limits'),
(3, 'PREMIUM', 'Premium Tier', 'Full access with unlimited features')
ON CONFLICT (tier_id) DO NOTHING;

-- Create role_master table
CREATE TABLE IF NOT EXISTS role_master (
    role_id VARCHAR(50) PRIMARY KEY,
    slug VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    role_type VARCHAR(20) DEFAULT 'USER',
    level INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    is_system_role BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Insert ADMIN role
INSERT INTO role_master (role_id, slug, name, description, role_type, level, is_active, is_system_role) VALUES
('admin-role-id', 'ADMIN', 'Administrator', 'System administrator with full access', 'SYSTEM', 10, TRUE, TRUE)
ON CONFLICT (role_id) DO NOTHING;

-- Create user_role table
CREATE TABLE IF NOT EXISTS user_role (
    user_role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    role_id VARCHAR(50) NOT NULL,
    assigned_by VARCHAR(255),
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES role_master(role_id) ON DELETE CASCADE,
    UNIQUE(user_id, role_id)
);

-- Create user_secret table
CREATE TABLE IF NOT EXISTS user_secret (
    secret_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    credential_hash VARCHAR(255) NOT NULL,
    credential_algorithm VARCHAR(50) NOT NULL DEFAULT 'BCRYPT',
    credential_strength INTEGER NOT NULL DEFAULT 10,
    credential_salt VARCHAR(100),
    credential_modified_at TIMESTAMP,
    credential_modified_by VARCHAR(255),
    credential_change_reason VARCHAR(500),
    last_successful_login TIMESTAMP,
    last_login_ip VARCHAR(45),
    last_login_user_agent TEXT,
    failed_login_attempts INTEGER DEFAULT 0,
    account_locked_until TIMESTAMP,
    security_flags TEXT,
    is_encrypted BOOLEAN NOT NULL DEFAULT FALSE,
    encryption_status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE
);

-- Create audit_master table
CREATE TABLE IF NOT EXISTS audit_master (
    audit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id VARCHAR(255),
    old_values TEXT,
    new_values TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE SET NULL
);

-- Create content_base table
CREATE TABLE IF NOT EXISTS content_base (
    content_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    content TEXT,
    excerpt TEXT,
    featured_image VARCHAR(500),
    tags TEXT,
    categories TEXT,
    metadata JSONB,
    views INTEGER DEFAULT 0,
    likes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    is_published BOOLEAN DEFAULT FALSE,
    is_featured BOOLEAN DEFAULT FALSE,
    is_archived BOOLEAN DEFAULT FALSE,
    sync_status VARCHAR(20) DEFAULT 'PENDING',
    sync_hash VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE CASCADE,
    UNIQUE(user_id, slug)
);

-- Create content_interaction table
CREATE TABLE IF NOT EXISTS content_interaction (
    interaction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content_id UUID NOT NULL,
    user_id UUID,
    interaction_type VARCHAR(50) NOT NULL,
    interaction_content TEXT,
    is_public BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    is_web3 BOOLEAN DEFAULT FALSE,
    sync_status VARCHAR(20) DEFAULT 'PENDING',
    interaction_hash VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (content_id) REFERENCES content_base(content_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user_master(user_id) ON DELETE SET NULL
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_user_master_email ON user_master(email);
CREATE INDEX IF NOT EXISTS idx_user_secret_user_id ON user_secret(user_id);
CREATE INDEX IF NOT EXISTS idx_user_secret_encryption_status ON user_secret(encryption_status);
CREATE INDEX IF NOT EXISTS idx_audit_master_user_id ON audit_master(user_id);
CREATE INDEX IF NOT EXISTS idx_audit_master_action ON audit_master(action);
CREATE INDEX IF NOT EXISTS idx_content_base_user_id ON content_base(user_id);
CREATE INDEX IF NOT EXISTS idx_content_base_slug ON content_base(slug);
CREATE INDEX IF NOT EXISTS idx_content_base_is_published ON content_base(is_published);
CREATE INDEX IF NOT EXISTS idx_content_interaction_content_id ON content_interaction(content_id);
CREATE INDEX IF NOT EXISTS idx_content_interaction_user_id ON content_interaction(user_id);
