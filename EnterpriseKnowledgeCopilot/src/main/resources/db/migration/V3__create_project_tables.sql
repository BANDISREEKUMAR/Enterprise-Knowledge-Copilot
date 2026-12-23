-- V3: CREATE PROJECT MANAGEMENT TABLES

CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    name VARCHAR(150) NOT NULL,

    project_key VARCHAR(50) NOT NULL,

    description TEXT,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    created_by UUID NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_projects_project_key UNIQUE (project_key),

    CONSTRAINT fk_projects_created_by
        FOREIGN KEY (created_by)
        REFERENCES app_users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_projects_name_not_empty
        CHECK (TRIM(name) <> ''),

    CONSTRAINT chk_projects_project_key_not_empty
        CHECK (TRIM(project_key) <> '')
);

CREATE INDEX idx_projects_created_by
    ON projects(created_by);

CREATE INDEX idx_projects_status
    ON projects(status);


-- PROJECT MEMBERSHIPS

CREATE TABLE project_memberships (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    project_id UUID NOT NULL,

    user_id UUID NOT NULL,

    project_role VARCHAR(30) NOT NULL DEFAULT 'MEMBER',

    membership_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    joined_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_project_member
        UNIQUE (project_id, user_id),

    CONSTRAINT fk_project_memberships_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_project_memberships_user
        FOREIGN KEY (user_id)
        REFERENCES app_users(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_project_memberships_project_id
    ON project_memberships(project_id);

CREATE INDEX idx_project_memberships_user_id
    ON project_memberships(user_id);

CREATE INDEX idx_project_memberships_status
    ON project_memberships(membership_status);
