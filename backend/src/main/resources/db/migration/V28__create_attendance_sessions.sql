CREATE TABLE attendance_session (
    id BIGSERIAL PRIMARY KEY,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    module_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL,
    qr_code VARCHAR(255) NOT NULL UNIQUE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_session_module FOREIGN KEY (module_id) REFERENCES module(id),
    CONSTRAINT fk_session_teacher FOREIGN KEY (teacher_id) REFERENCES users(id)
);

CREATE INDEX idx_session_date ON attendance_session(date);
CREATE INDEX idx_session_module ON attendance_session(module_id);
CREATE INDEX idx_session_teacher ON attendance_session(teacher_id);
CREATE INDEX idx_session_active ON attendance_session(is_active);
CREATE INDEX idx_session_qr ON attendance_session(qr_code);
