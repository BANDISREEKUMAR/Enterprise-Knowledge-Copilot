ALTER TABLE document_versions
    ADD COLUMN IF NOT EXISTS extraction_status VARCHAR(30)
        NOT NULL DEFAULT 'PENDING',
    ADD COLUMN IF NOT EXISTS extracted_text TEXT,
    ADD COLUMN IF NOT EXISTS extraction_error TEXT,
    ADD COLUMN IF NOT EXISTS extracted_at TIMESTAMP WITH TIME ZONE;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'chk_document_extraction_status'
          AND conrelid = 'public.document_versions'::regclass
    ) THEN
        ALTER TABLE document_versions
            ADD CONSTRAINT chk_document_extraction_status
            CHECK (
                extraction_status IN (
                    'PENDING',
                    'PROCESSING',
                    'COMPLETED',
                    'FAILED'
                )
            );
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_document_versions_extraction_status
    ON document_versions(extraction_status);