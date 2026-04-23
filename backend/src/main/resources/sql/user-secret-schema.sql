-- User Secret Table Schema
-- Secure storage for password hashes and security tracking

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
    
    CONSTRAINT fk_user_secret_user 
        FOREIGN KEY (user_id) 
        REFERENCES user_master(user_id) 
        ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX idx_user_secret_user_id ON user_secret(user_id);
CREATE INDEX idx_user_secret_encryption_status ON user_secret(encryption_status);
CREATE INDEX idx_user_secret_account_locked ON user_secret(account_locked_until);
CREATE INDEX idx_user_secret_last_login ON user_secret(last_successful_login);

-- Create password_history table for tracking password changes
CREATE TABLE IF NOT EXISTS password_history (
    password_history_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    old_password_hash VARCHAR(255),
    change_reason VARCHAR(500),
    changed_by VARCHAR(255),
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_password_history_user 
        FOREIGN KEY (user_id) 
        REFERENCES user_master(user_id) 
        ON DELETE CASCADE
);

-- Create indexes for password history
CREATE INDEX idx_password_history_user_id ON password_history(user_id);
CREATE INDEX idx_password_history_created_at ON password_history(created_at);

-- Create security_events table for comprehensive audit logging
CREATE TABLE IF NOT EXISTS security_events (
    security_event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID,
    event_type VARCHAR(50) NOT NULL,
    event_status VARCHAR(20) NOT NULL,
    event_details TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    device_fingerprint VARCHAR(255),
    risk_score INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_security_events_user 
        FOREIGN KEY (user_id) 
        REFERENCES user_master(user_id) 
        ON DELETE SET NULL
);

-- Create indexes for security events
CREATE INDEX idx_security_events_user_id ON security_events(user_id);
CREATE INDEX idx_security_events_type ON security_events(event_type);
CREATE INDEX idx_security_events_created_at ON security_events(created_at);
CREATE INDEX idx_security_events_risk_score ON security_events(risk_score);

-- Insert initial user_secret for Dhamodaran user
INSERT INTO user_secret (
    user_id,
    credential_hash,
    credential_algorithm,
    credential_strength,
    credential_modified_at,
    credential_modified_by,
    credential_change_reason,
    is_encrypted,
    encryption_status
) VALUES (
    '550e8400-e29b-41d4-a716-446655440001',
    '$2b$10$9bc5de9c88112984800158ce16a1468718c78e3653206dfc4f040',
    'BCRYPT',
    10,
    CURRENT_TIMESTAMP,
    'system_initialization',
    'Initial password setup for admin user',
    TRUE,
    'COMPLETED'
) ON CONFLICT (user_id) DO NOTHING;

-- Insert sample security events for Dhamodaran user
INSERT INTO security_events (
    user_id,
    event_type,
    event_status,
    event_details,
    ip_address,
    user_agent,
    risk_score
) VALUES 
(
    '550e8400-e29b-41d4-a716-446655440001',
    'PASSWORD_ENCRYPTION',
    'SUCCESS',
    'Password encrypted successfully during initialization',
    '127.0.0.1',
    'System Initialization',
    0
),
(
    '550e8400-e29b-41d4-a716-446655440001',
    'ACCOUNT_SETUP',
    'SUCCESS',
    'Admin account setup completed',
    '127.0.0.1',
    'System Initialization',
    0
) ON CONFLICT DO NOTHING;
