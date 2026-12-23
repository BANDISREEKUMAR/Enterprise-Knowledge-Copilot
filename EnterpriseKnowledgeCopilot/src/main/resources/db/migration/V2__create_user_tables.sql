-- =====================================================
-- V2: CREATE USER MANAGEMENT TABLES
-- Enterprise Knowledge Copilot
-- =====================================================

-- 1. USERS TABLE

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    email VARCHAR(255) NOT NULL,

    password VARCHAR(255) NOT NULL,

    first_name VARCHAR(100) NOT NULL,

    last_name VARCHAR(100) NOT NULL,

    enabled BOOLEAN NOT NULL DEFAULT TRUE,

    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    created_by UUID,

    updated_by UUID,

    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT chk_users_email_not_empty
        CHECK (TRIM(email) <> ''),

    CONSTRAINT chk_users_first_name_not_empty
        CHECK (TRIM(first_name) <> ''),

    CONSTRAINT chk_users_last_name_not_empty
        CHECK (TRIM(last_name) <> '')
);


-- 2. ROLES TABLE

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    name VARCHAR(50) NOT NULL,

    description VARCHAR(255),

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_roles_name UNIQUE (name),

    CONSTRAINT chk_roles_name_not_empty
        CHECK (TRIM(name) <> '')
);


-- 3. USER_ROLES JOIN TABLE

CREATE TABLE user_roles (
    user_id UUID NOT NULL,

    role_id UUID NOT NULL,

    assigned_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    assigned_by UUID,

    CONSTRAINT pk_user_roles
        PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_user_roles_assigned_by
        FOREIGN KEY (assigned_by)
        REFERENCES users(id)
        ON DELETE SET NULL
);


-- 4. INDEXES

CREATE INDEX idx_users_enabled
    ON users(enabled);

CREATE INDEX idx_users_created_at
    ON users(created_at);

CREATE INDEX idx_user_roles_role_id
    ON user_roles(role_id);

CREATE INDEX idx_user_roles_assigned_by
    ON user_roles(assigned_by);


-- 5. INITIAL ROLE DATA

INSERT INTO roles (name, description)
VALUES
    ('ROLE_ADMIN', 'Enterprise application administrator'),
    ('ROLE_EMPLOYEE', 'Standard enterprise employee'),
    ('ROLE_PROJECT_MANAGER', 'Project-level management permissions'),
    ('ROLE_DEVELOPER', 'Developer access'),
    ('ROLE_TESTER', 'Software testing access'),
    ('ROLE_BUSINESS_ANALYST', 'Business analysis access');


-- END OF V2 MIGRATION
