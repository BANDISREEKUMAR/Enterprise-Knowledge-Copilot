ALTER TABLE document_versions
    ADD COLUMN IF NOT EXISTS embedding_status VARCHAR(30)
        NOT NULL DEFAULT 'PENDING',
    ADD COLUMN IF NOT EXISTS chunk_count INTEGER
        NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS embedded_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS embedding_error TEXT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_document_embedding_status'
          AND conrelid = 'public.document_versions'::regclass
    ) THEN
        ALTER TABLE document_versions
            ADD CONSTRAINT chk_document_embedding_status
            CHECK (
                embedding_status IN (
                    'PENDING',
                    'PROCESSING',
                    'COMPLETED',
                    'FAILED',
                    'SUPERSEDED'
                )
            );
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_document_versions_embedding_status
    ON document_versions(embedding_status);

CREATE TABLE IF NOT EXISTS vector_store (
    id UUID PRIMARY KEY,
    content TEXT NOT NULL,
    metadata JSON NOT NULL DEFAULT '{}'::json,
    embedding VECTOR(768) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_vector_store_embedding_hnsw
    ON vector_store
    USING HNSW (embedding vector_cosine_ops);