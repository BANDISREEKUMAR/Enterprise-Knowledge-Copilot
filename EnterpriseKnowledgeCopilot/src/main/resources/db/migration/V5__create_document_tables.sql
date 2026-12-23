-- V5: CREATE DOCUMENT MANAGEMENT TABLES
-- Enterprise Knowledge Copilot

-- 1. DOCUMENTS TABLE

CREATE TABLE documents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    project_id UUID NOT NULL,

    uploaded_by UUID NOT NULL,

    title VARCHAR(255) NOT NULL,

    description TEXT,

    document_type VARCHAR(50),

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_documents_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_documents_uploaded_by
        FOREIGN KEY (uploaded_by)
        REFERENCES app_users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_documents_title_not_empty
        CHECK (TRIM(title) <> '')
);


-- 2. DOCUMENT VERSIONS TABLE

CREATE TABLE document_versions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    document_id UUID NOT NULL,

    version_number INTEGER NOT NULL,

    original_filename VARCHAR(500) NOT NULL,

    storage_key VARCHAR(1000) NOT NULL,

    mime_type VARCHAR(150),

    file_size BIGINT NOT NULL,

    checksum_sha256 VARCHAR(64),

    is_current BOOLEAN NOT NULL DEFAULT TRUE,

    uploaded_by UUID NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_document_version
        UNIQUE (document_id, version_number),

    CONSTRAINT fk_document_versions_document
        FOREIGN KEY (document_id)
        REFERENCES documents(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_document_versions_uploaded_by
        FOREIGN KEY (uploaded_by)
        REFERENCES app_users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_document_version_number
        CHECK (version_number > 0),

    CONSTRAINT chk_document_file_size
        CHECK (file_size >= 0),

    CONSTRAINT chk_document_filename_not_empty
        CHECK (TRIM(original_filename) <> ''),

    CONSTRAINT chk_document_storage_key_not_empty
        CHECK (TRIM(storage_key) <> '')
);


-- 3. INDEXES

CREATE INDEX idx_documents_project_id
    ON documents(project_id);

CREATE INDEX idx_documents_uploaded_by
    ON documents(uploaded_by);

CREATE INDEX idx_documents_status
    ON documents(status);

CREATE INDEX idx_documents_created_at
    ON documents(created_at DESC);


CREATE INDEX idx_document_versions_document_id
    ON document_versions(document_id);

CREATE INDEX idx_document_versions_uploaded_by
    ON document_versions(uploaded_by);

CREATE INDEX idx_document_versions_is_current
    ON document_versions(document_id, is_current);
