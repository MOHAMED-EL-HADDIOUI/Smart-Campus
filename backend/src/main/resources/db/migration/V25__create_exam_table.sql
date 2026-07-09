CREATE TABLE exam (
    id BIGSERIAL PRIMARY KEY,
    exam_code VARCHAR(30) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    module VARCHAR(150) NOT NULL,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room_id BIGINT,
    exam_session_id BIGINT NOT NULL,
    max_marks DOUBLE PRECISION NOT NULL DEFAULT 20.0,
    pass_marks DOUBLE PRECISION NOT NULL DEFAULT 10.0,
    type VARCHAR(20) NOT NULL DEFAULT 'FINAL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_exam_session FOREIGN KEY (exam_session_id) REFERENCES exam_session(id),
    CONSTRAINT fk_exam_room FOREIGN KEY (room_id) REFERENCES classroom(id)
);

CREATE INDEX idx_exam_session ON exam(exam_session_id);
CREATE INDEX idx_exam_room ON exam(room_id);
CREATE INDEX idx_exam_date ON exam(date);
CREATE INDEX idx_exam_module ON exam(module);
CREATE INDEX idx_exam_type ON exam(type);
