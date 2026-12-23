-- V4: CREATE CONVERSATION TABLE

CREATE TABLE conversations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    user_id UUID NOT NULL,

    project_id UUID,

    title VARCHAR(255) NOT NULL DEFAULT 'New Conversation',

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_conversations_user
        FOREIGN KEY (user_id)
        REFERENCES app_users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_conversations_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE SET NULL
);

CREATE INDEX idx_conversations_user_id
    ON conversations(user_id);

CREATE INDEX idx_conversations_project_id
    ON conversations(project_id);

CREATE INDEX idx_conversations_status
    ON conversations(status);

CREATE INDEX idx_conversations_updated_at
    ON conversations(updated_at DESC);


-- CHAT MESSAGES TABLE

CREATE TABLE chat_messages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),

    conversation_id UUID NOT NULL,

    sender_type VARCHAR(30) NOT NULL,

    content TEXT NOT NULL,

    model_name VARCHAR(150),

    prompt_tokens INTEGER,

    completion_tokens INTEGER,

    total_tokens INTEGER,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_chat_messages_conversation
        FOREIGN KEY (conversation_id)
        REFERENCES conversations(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_chat_messages_sender_type
        CHECK (TRIM(sender_type) <> ''),

    CONSTRAINT chk_chat_messages_prompt_tokens
        CHECK (prompt_tokens IS NULL OR prompt_tokens >= 0),

    CONSTRAINT chk_chat_messages_completion_tokens
        CHECK (completion_tokens IS NULL OR completion_tokens >= 0),

    CONSTRAINT chk_chat_messages_total_tokens
        CHECK (total_tokens IS NULL OR total_tokens >= 0)
);

CREATE INDEX idx_chat_messages_conversation_id
    ON chat_messages(conversation_id);

CREATE INDEX idx_chat_messages_created_at
    ON chat_messages(created_at);
