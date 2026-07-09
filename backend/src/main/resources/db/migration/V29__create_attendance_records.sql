CREATE TABLE attendance_record (
    id BIGSERIAL PRIMARY KEY,
    attendance_session_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    check_in_time TIMESTAMP,
    method VARCHAR(20) NOT NULL,
    is_late BOOLEAN DEFAULT FALSE,
    late_minutes INT DEFAULT 0,
    justified BOOLEAN DEFAULT FALSE,
    justification TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_record_session FOREIGN KEY (attendance_session_id) REFERENCES attendance_session(id),
    CONSTRAINT fk_record_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT uk_record_session_student UNIQUE (attendance_session_id, student_id)
);

CREATE INDEX idx_record_session ON attendance_record(attendance_session_id);
CREATE INDEX idx_record_student ON attendance_record(student_id);
CREATE INDEX idx_record_status ON attendance_record(status);
