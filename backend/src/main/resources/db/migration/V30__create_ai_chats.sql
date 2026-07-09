CREATE TABLE ai_chat (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    response TEXT NOT NULL,
    chat_type VARCHAR(30) DEFAULT 'GENERAL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_chat_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_chat_user ON ai_chat(user_id);
CREATE INDEX idx_chat_type ON ai_chat(chat_type);
CREATE INDEX idx_chat_created ON ai_chat(created_at);
